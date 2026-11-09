package com.example.network

import com.example.data.model.CommandRequest
import com.example.data.model.CommandResponse
import com.example.data.model.QualityProfile
import com.example.data.model.QueueResponse
import com.example.data.model.RootFolder
import com.example.data.model.SeriesAddRequest
import com.example.data.model.SonarrEpisode
import com.example.data.model.SonarrSeries
import com.example.data.model.SystemStatus
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SonarrApi {

    @GET("api/v3/system/status")
    suspend fun getSystemStatus(): SystemStatus

    @GET("api/v3/rootfolder")
    suspend fun getRootFolders(): List<RootFolder>

    @GET("api/v3/qualityprofile")
    suspend fun getQualityProfiles(): List<QualityProfile>

    @GET("api/v3/series")
    suspend fun getSeries(): List<SonarrSeries>

    @GET("api/v3/series/{id}")
    suspend fun getSeriesById(@Path("id") id: Int): SonarrSeries

    @GET("api/v3/series/lookup")
    suspend fun lookupSeries(@Query("term") term: String): List<SonarrSeries>

    @POST("api/v3/series")
    suspend fun addSeries(@Body request: SeriesAddRequest): SonarrSeries

    @PUT("api/v3/series/{id}")
    suspend fun updateSeries(@Path("id") id: Int, @Body series: SonarrSeries): SonarrSeries

    @DELETE("api/v3/series/{id}")
    suspend fun deleteSeries(
        @Path("id") id: Int,
        @Query("deleteFiles") deleteFiles: Boolean = false
    ): Response<Unit>

    @POST("api/v3/command")
    suspend fun executeCommand(@Body command: CommandRequest): CommandResponse

    @GET("api/v3/queue")
    suspend fun getQueue(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50,
        @Query("includeUnknownSeriesItems") includeUnknownSeriesItems: Boolean = true
    ): QueueResponse

    @GET("api/v3/calendar")
    suspend fun getCalendar(
        @Query("start") start: String,
        @Query("end") end: String,
        @Query("unmonitored") unmonitored: Boolean = true
    ): List<SonarrEpisode>
}
