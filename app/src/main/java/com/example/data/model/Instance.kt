package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class InstanceType(val displayName: String, val defaultPort: Int, val isMovie: Boolean) {
    RADARR("Radarr", 7878, true),
    SONARR("Sonarr", 8989, false)
}

@Entity(tableName = "server_instances")
data class ServerInstance(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: InstanceType,
    val baseUrl: String,
    val encryptedApiKey: String,
    val basicAuthUsername: String? = null,
    val encryptedBasicAuthPassword: String? = null,
    val allowSelfSignedCerts: Boolean = false,
    val defaultRootFolderPath: String? = null,
    val defaultQualityProfileId: Int? = null,
    val isDefault: Boolean = false,
    val lastTestedAt: Long? = null,
    val lastStatusOk: Boolean? = null,
    val lastStatusMessage: String? = null,
    val serverVersion: String? = null
)
