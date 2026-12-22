// Backs the server sync section of the settings screen: server settings, manual sync and its status text.
package com.gamenotif.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.AppContainer
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.sync.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SyncSettingsViewModel(private val container: AppContainer) : ViewModel() {
    private val _syncStatus = MutableStateFlow("")
    val syncStatus: StateFlow<String> = _syncStatus

    val syncBaseUrl: String get() = container.syncConfig.baseUrl
    val syncToken: String get() = container.syncConfig.token
    val isConfigured: Boolean get() = container.syncConfig.isConfigured
    val lastSyncAt: Long get() = container.syncConfig.lastSyncAt

    fun saveSyncSettings(baseUrl: String, token: String) {
        container.syncConfig.baseUrl = baseUrl.trim()
        container.syncConfig.token = token.trim()
        container.startSyncIfConfigured()
    }

    fun syncNow() = launchLogged(TAG, "sync now") {
        _syncStatus.value = "Syncing..."
        _syncStatus.value = when (val result = container.syncEngine.sync()) {
            is SyncResult.Success -> "Synced: ${result.pulled} pulled, ${result.pushed} pushed"
            SyncResult.NotConfigured -> "Set the server URL and token first"
            is SyncResult.Failure -> "Failed: ${result.message}"
        }
    }

    companion object {
        private const val TAG = "SyncSettingsViewModel"

        val Factory = viewModelFactory {
            initializer { SyncSettingsViewModel((this[APPLICATION_KEY] as GameNotifApp).container) }
        }
    }
}
