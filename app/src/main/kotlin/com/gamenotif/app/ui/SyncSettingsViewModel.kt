// Backs the server sync section of the settings screen: server settings, manual sync and its status text.
package com.gamenotif.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.AppContainer
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import com.gamenotif.app.sync.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SyncSettingsViewModel(private val container: AppContainer) : ViewModel() {
    private val _syncStatus = MutableStateFlow<UiText?>(null)
    val syncStatus: StateFlow<UiText?> = _syncStatus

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
        _syncStatus.value = UiText(R.string.sync_running)
        _syncStatus.value = when (val result = container.syncEngine.sync()) {
            is SyncResult.Success -> UiText(R.string.sync_success, listOf(result.pulled, result.pushed))
            SyncResult.NotConfigured -> UiText(R.string.sync_not_configured)
            is SyncResult.Failure -> result.message
        }
    }

    companion object {
        private const val TAG = "SyncSettingsViewModel"

        val Factory = viewModelFactory {
            initializer { SyncSettingsViewModel((this[APPLICATION_KEY] as GameNotifApp).container) }
        }
    }
}
