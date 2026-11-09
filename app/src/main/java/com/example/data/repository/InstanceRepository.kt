package com.example.data.repository

import com.example.data.db.InstanceDao
import com.example.data.model.InstanceType
import com.example.data.model.ServerInstance
import com.example.data.model.SystemStatus
import com.example.network.ArrHttpClientFactory
import com.example.network.RadarrApi
import com.example.network.SonarrApi
import com.example.security.KeystoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InstanceRepository(
    private val dao: InstanceDao,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    val allInstances: Flow<List<ServerInstance>> = dao.getAllInstances()

    private val _activeInstance = MutableStateFlow<ServerInstance?>(null)
    val activeInstance: StateFlow<ServerInstance?> = _activeInstance.asStateFlow()

    init {
        scope.launch {
            val defaultInst = dao.getDefaultInstance() ?: dao.getAllInstancesSync().firstOrNull()
            _activeInstance.value = defaultInst
        }
    }

    suspend fun setActiveInstance(instance: ServerInstance) {
        _activeInstance.value = instance
    }

    suspend fun switchActiveInstanceById(id: String) {
        val found = dao.getInstanceByIdSync(id)
        if (found != null) {
            _activeInstance.value = found
        }
    }

    suspend fun saveInstance(
        id: String?,
        name: String,
        type: InstanceType,
        baseUrl: String,
        plainApiKey: String,
        basicAuthUsername: String?,
        plainBasicAuthPassword: String?,
        allowSelfSignedCerts: Boolean,
        defaultRootFolder: String? = null,
        defaultQualityProfileId: Int? = null,
        isDefault: Boolean = false
    ): ServerInstance = withContext(Dispatchers.IO) {
        val existing = id?.let { dao.getInstanceByIdSync(it) }

        val encryptedKey = if (plainApiKey.isNotBlank()) {
            KeystoreManager.encrypt(plainApiKey.trim())
        } else {
            existing?.encryptedApiKey ?: ""
        }

        val encryptedPass = if (!plainBasicAuthPassword.isNullOrBlank()) {
            KeystoreManager.encrypt(plainBasicAuthPassword)
        } else {
            existing?.encryptedBasicAuthPassword
        }

        val instance = ServerInstance(
            id = id ?: java.util.UUID.randomUUID().toString(),
            name = name.trim(),
            type = type,
            baseUrl = baseUrl.trim(),
            encryptedApiKey = encryptedKey,
            basicAuthUsername = basicAuthUsername?.trim()?.ifBlank { null },
            encryptedBasicAuthPassword = encryptedPass,
            allowSelfSignedCerts = allowSelfSignedCerts,
            defaultRootFolderPath = defaultRootFolder ?: existing?.defaultRootFolderPath,
            defaultQualityProfileId = defaultQualityProfileId ?: existing?.defaultQualityProfileId,
            isDefault = isDefault || (dao.getAllInstancesSync().isEmpty()),
            lastTestedAt = existing?.lastTestedAt,
            lastStatusOk = existing?.lastStatusOk,
            lastStatusMessage = existing?.lastStatusMessage,
            serverVersion = existing?.serverVersion
        )

        if (instance.isDefault) {
            dao.clearDefaultFlags()
        }

        dao.insertInstance(instance)

        if (_activeInstance.value == null || _activeInstance.value?.id == instance.id || instance.isDefault) {
            _activeInstance.value = instance
        }

        instance
    }

    suspend fun deleteInstance(id: String) = withContext(Dispatchers.IO) {
        dao.deleteInstanceById(id)
        if (_activeInstance.value?.id == id) {
            val remaining = dao.getAllInstancesSync()
            _activeInstance.value = remaining.firstOrNull()
        }
    }

    suspend fun setAsDefault(id: String) = withContext(Dispatchers.IO) {
        dao.clearDefaultFlags()
        dao.setDefaultInstance(id)
        val updated = dao.getInstanceByIdSync(id)
        if (updated != null) {
            _activeInstance.value = updated
        }
    }

    suspend fun updateDefaults(
        instanceId: String,
        rootFolder: String?,
        qualityProfileId: Int?
    ) = withContext(Dispatchers.IO) {
        val inst = dao.getInstanceByIdSync(instanceId) ?: return@withContext
        val updated = inst.copy(
            defaultRootFolderPath = rootFolder,
            defaultQualityProfileId = qualityProfileId
        )
        dao.updateInstance(updated)
        if (_activeInstance.value?.id == instanceId) {
            _activeInstance.value = updated
        }
    }

    suspend fun testConnection(instance: ServerInstance): Result<SystemStatus> = withContext(Dispatchers.IO) {
        try {
            val okHttpClient = ArrHttpClientFactory.createOkHttpClient(
                encryptedApiKey = instance.encryptedApiKey,
                basicAuthUsername = instance.basicAuthUsername,
                encryptedBasicAuthPassword = instance.encryptedBasicAuthPassword,
                allowSelfSignedCerts = instance.allowSelfSignedCerts
            )
            val retrofit = ArrHttpClientFactory.createRetrofit(instance.baseUrl, okHttpClient)

            val status: SystemStatus = when (instance.type) {
                InstanceType.RADARR -> {
                    val api = retrofit.create(RadarrApi::class.java)
                    api.getSystemStatus()
                }
                InstanceType.SONARR -> {
                    val api = retrofit.create(SonarrApi::class.java)
                    api.getSystemStatus()
                }
            }

            val testedAt = System.currentTimeMillis()
            val versionStr = status.version ?: "Connected"
            dao.updateTestResult(instance.id, testedAt, true, "Success: v$versionStr", versionStr)

            // Update in-memory active instance if it's the current one
            if (_activeInstance.value?.id == instance.id) {
                _activeInstance.value = instance.copy(
                    lastTestedAt = testedAt,
                    lastStatusOk = true,
                    lastStatusMessage = "Success: v$versionStr",
                    serverVersion = versionStr
                )
            }

            Result.success(status)
        } catch (e: Exception) {
            val testedAt = System.currentTimeMillis()
            val errorMsg = e.localizedMessage ?: "Connection error"
            dao.updateTestResult(instance.id, testedAt, false, errorMsg, null)

            if (_activeInstance.value?.id == instance.id) {
                _activeInstance.value = instance.copy(
                    lastTestedAt = testedAt,
                    lastStatusOk = false,
                    lastStatusMessage = errorMsg
                )
            }

            Result.failure(e)
        }
    }
}
