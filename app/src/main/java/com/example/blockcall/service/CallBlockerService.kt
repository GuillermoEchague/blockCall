package com.example.blockcall.service

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import com.example.blockcall.data.AppDatabase
import com.example.blockcall.data.entity.CallLogEntry
import com.example.blockcall.data.repository.BlockRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CallBlockerService : CallScreeningService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: BlockRepository

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getDatabase(this)
        repository = BlockRepository(database.blockDao())
    }

    override fun onScreenCall(callDetails: Call.Details) {
        val phoneNumber = callDetails.handle?.schemeSpecificPart
        val isIncoming = callDetails.callDirection == Call.Details.DIRECTION_INCOMING

        if (!isIncoming) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        serviceScope.launch {
            val settings = repository.getSettingsSync()

            if (!settings.isBlockingEnabled) {
                allowCall(callDetails, phoneNumber)
                return@launch
            }

            if (phoneNumber.isNullOrEmpty()) {
                if (settings.blockPrivateNumbers) {
                    blockCall(callDetails, "Private Number", "Private number blocked")
                } else {
                    allowCall(callDetails, "Private Number")
                }
                return@launch
            }

            // 1. Check Whitelist (Priority)
            val whitelist = repository.getWhitelistSync()
            if (whitelist.any { it.number == phoneNumber }) {
                allowCall(callDetails, phoneNumber)
                return@launch
            }

            // 2. Check Blacklist
            val blacklist = repository.getBlacklistSync()
            val blacklistedEntry = blacklist.find { entry ->
                if (entry.isPrefix) {
                    phoneNumber.startsWith(entry.pattern)
                } else {
                    phoneNumber == entry.pattern
                }
            }

            if (blacklistedEntry != null) {
                blockCall(callDetails, phoneNumber, "Matched: ${blacklistedEntry.pattern}")
            } else {
                allowCall(callDetails, phoneNumber)
            }
        }
    }

    private fun allowCall(callDetails: Call.Details, phoneNumber: String?) {
        respondToCall(callDetails, CallResponse.Builder().build())
        logCall(phoneNumber ?: "Unknown", false)
    }

    private fun blockCall(callDetails: Call.Details, phoneNumber: String, reason: String) {
        val response = CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()

        respondToCall(callDetails, response)
        logCall(phoneNumber, true, reason)
    }

    private fun logCall(number: String, blocked: Boolean, reason: String? = null) {
        serviceScope.launch {
            repository.insertCallLog(
                CallLogEntry(
                    number = number,
                    timestamp = System.currentTimeMillis(),
                    blocked = blocked,
                    reason = reason
                )
            )
        }
    }
}
