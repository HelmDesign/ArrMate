package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QueueResponse(
    @Json(name = "page") val page: Int? = null,
    @Json(name = "pageSize") val pageSize: Int? = null,
    @Json(name = "totalRecords") val totalRecords: Int = 0,
    @Json(name = "records") val records: List<QueueItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QueueItem(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "trackedDownloadStatus") val trackedDownloadStatus: String? = null,
    @Json(name = "trackedDownloadState") val trackedDownloadState: String? = null,
    @Json(name = "statusMessages") val statusMessages: List<QueueStatusMessage>? = null,
    @Json(name = "errorMessage") val errorMessage: String? = null,
    @Json(name = "size") val size: Double? = 0.0,
    @Json(name = "sizeleft") val sizeleft: Double? = 0.0,
    @Json(name = "timeleft") val timeleft: String? = null,
    @Json(name = "estimatedCompletionTime") val estimatedCompletionTime: String? = null,
    @Json(name = "protocol") val protocol: String? = null,
    @Json(name = "downloadClient") val downloadClient: String? = null,
    @Json(name = "movie") val movie: RadarrMovie? = null,
    @Json(name = "series") val series: SonarrSeries? = null,
    @Json(name = "episode") val episode: SonarrEpisode? = null
)

@JsonClass(generateAdapter = true)
data class QueueStatusMessage(
    @Json(name = "title") val title: String? = null,
    @Json(name = "messages") val messages: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SonarrEpisode(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "seriesId") val seriesId: Int? = null,
    @Json(name = "seasonNumber") val seasonNumber: Int? = null,
    @Json(name = "episodeNumber") val episodeNumber: Int? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "airDateUtc") val airDateUtc: String? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "hasFile") val hasFile: Boolean = false,
    @Json(name = "monitored") val monitored: Boolean = true,
    @Json(name = "series") val series: SonarrSeries? = null
)
