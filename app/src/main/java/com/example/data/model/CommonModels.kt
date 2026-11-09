package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SystemStatus(
    @Json(name = "version") val version: String? = null,
    @Json(name = "instanceName") val instanceName: String? = null,
    @Json(name = "appName") val appName: String? = null,
    @Json(name = "osName") val osName: String? = null,
    @Json(name = "isProduction") val isProduction: Boolean? = null,
    @Json(name = "branch") val branch: String? = null
)

@JsonClass(generateAdapter = true)
data class RootFolder(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "path") val path: String,
    @Json(name = "freeSpace") val freeSpace: Long? = null,
    @Json(name = "totalSpace") val totalSpace: Long? = null
)

@JsonClass(generateAdapter = true)
data class QualityProfile(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String
)

@JsonClass(generateAdapter = true)
data class MediaImage(
    @Json(name = "coverType") val coverType: String? = null,
    @Json(name = "url") val url: String? = null,
    @Json(name = "remoteUrl") val remoteUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class CommandRequest(
    @Json(name = "name") val name: String,
    @Json(name = "movieIds") val movieIds: List<Int>? = null,
    @Json(name = "seriesId") val seriesId: Int? = null
)

@JsonClass(generateAdapter = true)
data class CommandResponse(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "commandName") val commandName: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "state") val state: String? = null
)
