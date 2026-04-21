package com.example.blockcall.data.dao

import androidx.room.*
import com.example.blockcall.data.entity.BlacklistEntry
import com.example.blockcall.data.entity.WhitelistEntry
import com.example.blockcall.data.entity.CallLogEntry
import com.example.blockcall.data.entity.AppSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockDao {
    // Blacklist
    @Query("SELECT * FROM blacklist")
    fun getAllBlacklist(): Flow<List<BlacklistEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlacklist(entry: BlacklistEntry)

    @Delete
    suspend fun deleteBlacklist(entry: BlacklistEntry)

    @Query("SELECT * FROM blacklist")
    suspend fun getBlacklistSync(): List<BlacklistEntry>

    // Whitelist
    @Query("SELECT * FROM whitelist")
    fun getAllWhitelist(): Flow<List<WhitelistEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWhitelist(entry: WhitelistEntry)

    @Delete
    suspend fun deleteWhitelist(entry: WhitelistEntry)

    @Query("SELECT * FROM whitelist")
    suspend fun getWhitelistSync(): List<WhitelistEntry>

    // Call Logs
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLogEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(entry: CallLogEntry)

    @Query("DELETE FROM call_logs")
    suspend fun clearCallLogs()

    // App Settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettings(): Flow<AppSettings?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsSync(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSettings(settings: AppSettings)
}
