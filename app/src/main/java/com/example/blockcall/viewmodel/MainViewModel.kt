package com.example.blockcall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.blockcall.data.entity.AppSettings
import com.example.blockcall.data.entity.BlacklistEntry
import com.example.blockcall.data.entity.WhitelistEntry
import com.example.blockcall.data.repository.BlockRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: BlockRepository) : ViewModel() {

    val blacklist: StateFlow<List<BlacklistEntry>> = repository.allBlacklist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val whitelist: StateFlow<List<WhitelistEntry>> = repository.allWhitelist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs = repository.allCallLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = repository.settings
        .map { it ?: AppSettings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun addBlacklist(pattern: String, isPrefix: Boolean) {
        viewModelScope.launch {
            repository.insertBlacklist(BlacklistEntry(pattern = pattern, isPrefix = isPrefix))
        }
    }

    fun removeBlacklist(entry: BlacklistEntry) {
        viewModelScope.launch {
            repository.deleteBlacklist(entry)
        }
    }

    fun addWhitelist(number: String) {
        viewModelScope.launch {
            repository.insertWhitelist(WhitelistEntry(number = number))
        }
    }

    fun removeWhitelist(entry: WhitelistEntry) {
        viewModelScope.launch {
            repository.deleteWhitelist(entry)
        }
    }

    fun toggleBlocking(enabled: Boolean) {
        viewModelScope.launch {
            val currentSettings = settings.value
            repository.updateSettings(currentSettings.copy(isBlockingEnabled = enabled))
        }
    }

    fun toggleBlockPrivate(enabled: Boolean) {
        viewModelScope.launch {
            val currentSettings = settings.value
            repository.updateSettings(currentSettings.copy(blockPrivateNumbers = enabled))
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearCallLogs()
        }
    }
}

class MainViewModelFactory(private val repository: BlockRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
