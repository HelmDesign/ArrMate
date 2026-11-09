package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SonarrSeason(
    @Json(name = "seasonNumber") val seasonNumber: Int,
    @Json(name = "monitored") val monitored: Boolean = true
)

@JsonClass(generateAdapter = true)
data class SonarrSeries(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String? = null,
    @Json(name = "sortTitle") val sortTitle: String? = null,
    @Json(name = "year") val year: Int? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "monitored") val monitored: Boolean = true,
    @Json(name = "status") val status: String? = null,
    @Json(name = "seriesType") val seriesType: String = "standard",
    @Json(name = "path") val path: String? = null,
    @Json(name = "qualityProfileId") val qualityProfileId: Int = 1,
    @Json(name = "seasonCount") val seasonCount: Int? = 0,
    @Json(name = "episodeCount") val episodeCount: Int? = 0,
    @Json(name = "episodeFileCount") val episodeFileCount: Int? = 0,
    @Json(name = "totalEpisodeCount") val totalEpisodeCount: Int? = 0,
    @Json(name = "sizeOnDisk") val sizeOnDisk: Long? = 0L,
    @Json(name = "rootFolderPath") val rootFolderPath: String? = null,
    @Json(name = "images") val images: List<MediaImage> = emptyList(),
    @Json(name = "seasons") val seasons: List<SonarrSeason> = emptyList(),
    @Json(name = "tvdbId") val tvdbId: Int? = null,
    @Json(name = "imdbId") val imdbId: String? = null,
    @Json(name = "titleSlug") val titleSlug: String? = null,
    @Json(name = "network") val network: String? = null,
    @Json(name = "genres") val genres: List<String> = emptyList(),
    @Json(name = "firstAired") val firstAired: String? = null
)

@JsonClass(generateAdapter = true)
data class SeriesAddOptions(
    @Json(name = "searchForMissingEpisodes") val searchForMissingEpisodes: Boolean = false,
    @Json(name = "monitor") val monitor: String = "all"
)

@JsonClass(generateAdapter = true)
data class SeriesAddRequest(
    @Json(name = "title") val title: String,
    @Json(name = "qualityProfileId") val qualityProfileId: Int,
    @Json(name = "titleSlug") val titleSlug: String,
    @Json(name = "images") val images: List<MediaImage> = emptyList(),
    @Json(name = "tvdbId") val tvdbId: Int,
    @Json(name = "year") val year: Int,
    @Json(name = "rootFolderPath") val rootFolderPath: String,
    @Json(name = "monitored") val monitored: Boolean = true,
    @Json(name = "seriesType") val seriesType: String = "standard",
    @Json(name = "seasonFolder") val seasonFolder: Boolean = true,
    @Json(name = "seasons") val seasons: List<SonarrSeason> = emptyList(),
    @Json(name = "addOptions") val addOptions: SeriesAddOptions = SeriesAddOptions()
)
