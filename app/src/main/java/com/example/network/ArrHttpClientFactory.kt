package com.example.network

import com.example.security.KeystoreManager
import com.example.utils.UrlUtils
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object ArrHttpClientFactory {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    /**
     * Builds an OkHttpClient configured for a specific instance.
     */
    fun createOkHttpClient(
        encryptedApiKey: String,
        basicAuthUsername: String? = null,
        encryptedBasicAuthPassword: String? = null,
        allowSelfSignedCerts: Boolean = false
    ): OkHttpClient {
        val apiKey = KeystoreManager.decrypt(encryptedApiKey)
        val basicAuthPassword = KeystoreManager.decrypt(encryptedBasicAuthPassword)

        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("X-Api-Key", apiKey)
                    .header("Accept", "application/json")

                if (!basicAuthUsername.isNullOrBlank() && basicAuthPassword.isNotBlank()) {
                    val authHeader = Credentials.basic(basicAuthUsername, basicAuthPassword)
                    requestBuilder.header("Authorization", authHeader)
                }

                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(RetryInterceptor(maxRetries = 2))

        if (allowSelfSignedCerts) {
            configureSelfSignedCertificates(builder)
        }

        return builder.build()
    }

    private fun configureSelfSignedCertificates(builder: OkHttpClient.Builder) {
        try {
            val trustAllCerts = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                }
            )

            val sslContext = SSLContext.getInstance("SSL").apply {
                init(null, trustAllCerts, SecureRandom())
            }

            builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            builder.hostnameVerifier { _, _ -> true }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Creates a Retrofit instance for the given base URL and OkHttpClient.
     */
    fun createRetrofit(baseUrl: String, okHttpClient: OkHttpClient): Retrofit {
        val validBaseUrl = UrlUtils.ensureTrailingSlash(baseUrl)
        return Retrofit.Builder()
            .baseUrl(validBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }
}

/**
 * Custom retry interceptor for transient IO failures.
 */
class RetryInterceptor(private val maxRetries: Int = 2) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response: Response? = null
        var lastException: IOException? = null
        var tryCount = 0

        while (tryCount <= maxRetries) {
            try {
                response = chain.proceed(request)
                if (response.isSuccessful || tryCount >= maxRetries) {
                    return response
                }
                // Don't retry client errors (400-499)
                if (response.code in 400..499) {
                    return response
                }
                response.close()
            } catch (e: IOException) {
                lastException = e
                if (tryCount >= maxRetries) throw e
            }
            tryCount++
            try {
                Thread.sleep(300L * tryCount)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        return response ?: throw (lastException ?: IOException("Network request failed after $maxRetries retries"))
    }
}
