// Backs the update banner and the updates section of the settings screen.
package com.gamenotif.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.update.UpdateManager
import java.time.Instant

class UpdateViewModel(private val manager: UpdateManager) : ViewModel() {
    val state = manager.state
    val status = manager.status
    val checking = manager.checking
    val installedVersion: String get() = manager.installedVersion()
    val lastCheckAt: Long get() = manager.config.lastCheckAt

    var enabled: Boolean
        get() = manager.config.enabled
        set(value) { manager.config.enabled = value }

    fun checkIfDue() = manager.checkIfDue(Instant.now().toEpochMilli())

    fun checkNow() = manager.checkNow(Instant.now().toEpochMilli())

    fun update() = manager.update()

    fun later() = manager.later()

    companion object {
        val Factory = viewModelFactory {
            initializer { UpdateViewModel((this[APPLICATION_KEY] as GameNotifApp).container.updateManager) }
        }
    }
}
