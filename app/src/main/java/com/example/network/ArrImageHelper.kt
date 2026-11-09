package com.example.network

import com.example.data.model.MediaImage
import com.example.data.model.ServerInstance
import com.example.security.KeystoreManager
import com.example.utils.UrlUtils

object ArrImageHelper {

    fun getPosterUrl(images: List<MediaImage>?, instance: ServerInstance?): String? {
        if (images.isNullOrEmpty()) return null

        val poster = images.firstOrNull { it.coverType.equals("poster", ignoreCase = true) }
            ?: images.firstOrNull()

        return resolveImageUrl(poster, instance)
    }

    fun getBannerUrl(images: List<MediaImage>?, instance: ServerInstance?): String? {
        if (images.isNullOrEmpty()) return null

        val banner = images.firstOrNull {
            it.coverType.equals("banner", ignoreCase = true) ||
                    it.coverType.equals("fanart", ignoreCase = true)
        } ?: images.firstOrNull()

        return resolveImageUrl(banner, instance)
    }

    fun resolveImageUrl(image: MediaImage?, instance: ServerInstance?): String? {
        if (image == null) return null

        // 1. Prefer high-quality remote URL from TMDb/TVDb if present
        if (!image.remoteUrl.isNullOrBlank() &&
            (image.remoteUrl.startsWith("http://") || image.remoteUrl.startsWith("https://"))
        ) {
            return image.remoteUrl
        }

        // 2. Otherwise resolve relative server URL using the instance host & api key
        val relativeUrl = image.url
        if (!relativeUrl.isNullOrBlank() && instance != null) {
            val baseUrl = UrlUtils.normalizeUrl(instance.baseUrl)
            val cleanedRelative = if (relativeUrl.startsWith("/")) relativeUrl else "/$relativeUrl"
            val apiKey = KeystoreManager.decrypt(instance.encryptedApiKey)

            val separator = if (cleanedRelative.contains("?")) "&" else "?"
            return "$baseUrl$cleanedRelative${separator}apikey=$apiKey"
        }

        return image.remoteUrl
    }
}
