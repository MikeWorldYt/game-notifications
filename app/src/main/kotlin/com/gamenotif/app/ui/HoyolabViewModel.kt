// Backs the HoYoLAB screen and the edit screen's sync button; the stored cookies are never exposed back to the UI.
package com.gamenotif.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.AppContainer
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.hoyolab.HoyolabCookies
import com.gamenotif.app.hoyolab.HoyolabGame
import com.gamenotif.core.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HoyolabViewModel(private val container: AppContainer) : ViewModel() {
    data class UiState(
        val enabled: Boolean = false,
        val hasCookies: Boolean = false,
        val status: String = "",
        val lastSyncAt: Long = 0L,
        val busy: Boolean = false,
    )

    private val config get() = container.hoyolabConfig
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun reload() {
        _state.value = UiState(config.enabled, config.hasCookies, config.lastStatus, config.lastSyncAt, _state.value.busy)
    }

    fun setEnabled(enabled: Boolean) {
        config.enabled = enabled
        reload()
    }

    // Returns false when the paste holds no usable login pair; nothing is stored then.
    fun saveCookies(raw: String): Boolean {
        val cookies = HoyolabCookies.normalize(raw) ?: return false
        config.cookies = cookies
        config.lastStatus = "Cookies saved"
        reload()
        return true
    }

    fun removeCookies() {
        config.removeCookies()
        reload()
    }

    fun testConnection() = run("test HoYoLAB connection") { container.hoyolabSync.test() }

    fun syncNow(onDone: () -> Unit = {}) = run("sync from HoYoLAB") {
        container.hoyolabSync.sync()
        onDone()
    }

    fun canSync(task: Task): Boolean = config.isReady && HoyolabGame.of(task) != null

    private fun run(action: String, block: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.value = _state.value.copy(busy = true)
        launchLogged(TAG, action) {
            try {
                block()
            } finally {
                _state.value = _state.value.copy(busy = false)
                reload()
            }
        }
    }

    companion object {
        private const val TAG = "HoyolabViewModel"

        val Factory = viewModelFactory {
            initializer { HoyolabViewModel((this[APPLICATION_KEY] as GameNotifApp).container) }
        }
    }
}
