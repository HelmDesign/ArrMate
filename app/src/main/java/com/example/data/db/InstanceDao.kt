package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ServerInstance
import kotlinx.coroutines.flow.Flow

@Dao
interface InstanceDao {
    @Query("SELECT * FROM server_instances ORDER BY isDefault DESC, name ASC")
    fun getAllInstances(): Flow<List<ServerInstance>>

    @Query("SELECT * FROM server_instances ORDER BY isDefault DESC, name ASC")
    suspend fun getAllInstancesSync(): List<ServerInstance>

    @Query("SELECT * FROM server_instances WHERE id = :id LIMIT 1")
    fun getInstanceById(id: String): Flow<ServerInstance?>

    @Query("SELECT * FROM server_instances WHERE id = :id LIMIT 1")
    suspend fun getInstanceByIdSync(id: String): ServerInstance?

    @Query("SELECT * FROM server_instances WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultInstance(): ServerInstance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstance(instance: ServerInstance)

    @Update
    suspend fun updateInstance(instance: ServerInstance)

    @Delete
    suspend fun deleteInstance(instance: ServerInstance)

    @Query("DELETE FROM server_instances WHERE id = :id")
    suspend fun deleteInstanceById(id: String)

    @Query("UPDATE server_instances SET isDefault = 0")
    suspend fun clearDefaultFlags()

    @Query("UPDATE server_instances SET isDefault = 1 WHERE id = :id")
    suspend fun setDefaultInstance(id: String)

    @Query("UPDATE server_instances SET lastTestedAt = :testedAt, lastStatusOk = :statusOk, lastStatusMessage = :message, serverVersion = :version WHERE id = :id")
    suspend fun updateTestResult(id: String, testedAt: Long, statusOk: Boolean, message: String?, version: String?)
}
