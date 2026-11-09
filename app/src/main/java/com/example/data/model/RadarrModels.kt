package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RadarrMovie(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String? = null,
    @Json(name = "originalTitle") val originalTitle: String? = null,
    @Json(name = "year") val year: Int? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "monitored") val monitored: Boolean = true,
    @Json(name = "status") val status: String? = null,
    @Json(name = "path") val path: String? = null,
    @Json(name = "sizeOnDisk") val sizeOnDisk: Long? = 0L,
    @Json(name = "rootFolderPath") val rootFolderPath: String? = null,
    @Json(name = "qualityProfileId") val qualityProfileId: Int = 1,
    @Json(name = "minimumAvailability") val minimumAvailability: String = "announced",
    @Json(name = "images") val images: List<MediaImage> = emptyList(),
    @Json(name = "hasFile") val hasFile: Boolean = false,
    @Json(name = "isAvailable") val isAvailable: Boolean = false,
    @Json(name = "tmdbId") val tmdbId: Int? = null,
    @Json(name = "imdbId") val imdbId: String? = null,
    @Json(name = "titleSlug") val titleSlug: String? = null,
    @Json(name = "runtime") val runtime: Int? = null,
    @Json(name = "genres") val genres: List<String> = emptyList(),
    @Json(name = "inCinemas") val inCinemas: String? = null,
    @Json(name = "physicalRelease") val physicalRelease: String? = null,
    @Json(name = "digitalRelease") val digitalRelease: String? = null
)

@JsonClass(generateAdapter = true)
data class MovieAddOptions(
    @Json(name = "searchForMovie") val searchForMovie: Boolean = false
)

@JsonClass(generateAdapter = true)
data class MovieAddRequest(
    @Json(name = "title") val title: String,
    @Json(name = "qualityProfileId") val qualityProfileId: Int,
    @Json(name = "titleSlug") val titleSlug: String,
    @Json(name = "images") val images: List<MediaImage> = emptyList(),
    @Json(name = "tmdbId") val tmdbId: Int,
    @Json(name = "year") val year: Int,
    @Json(name = "rootFolderPath") val rootFolderPath: String,
    @Json(name = "monitored") val monitored: Boolean = true,
    @Json(name = "minimumAvailability") val minimumAvailability: String = "announced",
    @Json(name = "addOptions") val addOptions: MovieAddOptions = MovieAddOptions()
)
