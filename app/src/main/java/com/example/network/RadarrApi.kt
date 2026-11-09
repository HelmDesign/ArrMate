package com.example.network

import com.example.data.model.CommandRequest
import com.example.data.model.CommandResponse
import com.example.data.model.MovieAddRequest
import com.example.data.model.QualityProfile
import com.example.data.model.QueueResponse
import com.example.data.model.RadarrMovie
import com.example.data.model.RootFolder
import com.example.data.model.SystemStatus
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RadarrApi {

    @GET("api/v3/system/status")
    suspend fun getSystemStatus(): SystemStatus

    @GET("api/v3/rootfolder")
    suspend fun getRootFolders(): List<RootFolder>

    @GET("api/v3/qualityprofile")
    suspend fun getQualityProfiles(): List<QualityProfile>

    @GET("api/v3/movie")
    suspend fun getMovies(): List<RadarrMovie>

    @GET("api/v3/movie/{id}")
    suspend fun getMovieById(@Path("id") id: Int): RadarrMovie

    @GET("api/v3/movie/lookup")
    suspend fun lookupMovie(@Query("term") term: String): List<RadarrMovie>

    @POST("api/v3/movie")
    suspend fun addMovie(@Body request: MovieAddRequest): RadarrMovie

    @PUT("api/v3/movie/{id}")
    suspend fun updateMovie(@Path("id") id: Int, @Body movie: RadarrMovie): RadarrMovie

    @DELETE("api/v3/movie/{id}")
    suspend fun deleteMovie(
        @Path("id") id: Int,
        @Query("deleteFiles") deleteFiles: Boolean = false
    ): Response<Unit>

    @POST("api/v3/command")
    suspend fun executeCommand(@Body command: CommandRequest): CommandResponse

    @GET("api/v3/queue")
    suspend fun getQueue(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): QueueResponse

    @GET("api/v3/calendar")
    suspend fun getCalendar(
        @Query("start") start: String,
        @Query("end") end: String,
        @Query("unmonitored") unmonitored: Boolean = true
    ): List<RadarrMovie>
}
