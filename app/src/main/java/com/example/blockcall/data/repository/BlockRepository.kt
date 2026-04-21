package com.example.blockcall.data.repository

import com.example.blockcall.data.dao.BlockDao
import com.example.blockcall.data.entity.AppSettings
import com.example.blockcall.data.entity.BlacklistEntry
import com.example.blockcall.data.entity.CallLogEntry
import com.example.blockcall.data.entity.WhitelistEntry
import kotlinx.coroutines.flow.Flow

class BlockRepository(private val blockDao: BlockDao) {

    val allBlacklist: Flow<List<BlacklistEntry>> = blockDao.getAllBlacklist()
    val allWhitelist: Flow<List<WhitelistEntry>> = blockDao.getAllWhitelist()
    val allCallLogs: Flow<List<CallLogEntry>> = blockDao.getAllCallLogs()
    val settings: Flow<AppSettings?> = blockDao.getSettings()

    suspend fun insertBlacklist(entry: BlacklistEntry) = blockDao.insertBlacklist(entry)
    suspend fun deleteBlacklist(entry: BlacklistEntry) = blockDao.deleteBlacklist(entry)
    suspend fun getBlacklistSync() = blockDao.getBlacklistSync()

    suspend fun insertWhitelist(entry: WhitelistEntry) = blockDao.insertWhitelist(entry)
    suspend fun deleteWhitelist(entry: WhitelistEntry) = blockDao.deleteWhitelist(entry)
    suspend fun getWhitelistSync() = blockDao.getWhitelistSync()

    suspend fun insertCallLog(entry: CallLogEntry) = blockDao.insertCallLog(entry)
    suspend fun clearCallLogs() = blockDao.clearCallLogs()

    suspend fun getSettingsSync() = blockDao.getSettingsSync() ?: AppSettings()
    suspend fun updateSettings(settings: AppSettings) = blockDao.updateSettings(settings)
}
