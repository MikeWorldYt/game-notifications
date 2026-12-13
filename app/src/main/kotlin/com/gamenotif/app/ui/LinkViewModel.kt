// Backs an account-link screen and the edit screen's sync button; the stored secret is never exposed back to the UI.
package com.gamenotif.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.hoyolab.HoyolabCookies
import com.gamenotif.app.hoyolab.HoyolabGame
import com.gamenotif.app.link.LinkConfig
import com.gamenotif.app.skport.EndfieldSanity
import com.gamenotif.app.skport.SkportToken
import com.gamenotif.core.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class EditLink(
    val texts: LinkTexts,
    val canSync: (Task) -> Boolean,
    val sync: (onDone: () -> Unit) -> Unit,
    val status: String,
)

class LinkViewModel(
    val texts: LinkTexts,
    private val config: LinkConfig,
    private val normalize: (String) -> String?,
    private val test: suspend () -> String,
    private val sync: suspend () -> Int,
    private val matches: (Task) -> Boolean,
) : ViewModel() {
    data class UiState(
        val enabled: Boolean = false,
        val hasSecret: Boolean = false,
        val status: String = "",
        val lastSyncAt: Long = 0L,
        val busy: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun reload() {
        _state.value = UiState(config.enabled, config.hasSecret, config.lastStatus, config.lastSyncAt, _state.value.busy)
    }

    fun setEnabled(enabled: Boolean) {
        config.enabled = enabled
        reload()
    }

    // Returns false when the paste holds no usable credential; nothing is stored then.
    fun saveSecret(raw: String): Boolean {
        val secret = normalize(raw) ?: return false
        config.secret = secret
        config.lastStatus = texts.savedStatus
        reload()
        return true
    }

    fun removeSecret() {
        config.removeSecret()
        reload()
    }

    fun testConnection() = run("test ${texts.title} connection") { test() }

    fun syncNow(onDone: () -> Unit = {}) = run("sync from ${texts.title}") {
        sync()
        onDone()
    }

    fun canSync(task: Task): Boolean = config.isReady && matches(task)

    fun editLink(state: UiState): EditLink =
        EditLink(texts, ::canSync, ::syncNow, if (state.busy) texts.busy else state.status)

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
        private const val TAG = "LinkViewModel"

        val HoyolabFactory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as GameNotifApp).container
                LinkViewModel(
                    HOYOLAB_TEXTS, container.hoyolabConfig, HoyolabCookies::normalize,
                    { container.hoyolabSync.test() }, { container.hoyolabSync.sync() }, { HoyolabGame.of(it) != null },
                )
            }
        }

        val SkportFactory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as GameNotifApp).container
                LinkViewModel(
                    SKPORT_TEXTS, container.skportConfig, SkportToken::normalize,
                    { container.skportSync.test() }, { container.skportSync.sync() }, EndfieldSanity::matches,
                )
            }
        }
    }
}
