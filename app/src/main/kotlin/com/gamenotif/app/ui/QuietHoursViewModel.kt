// Backs the quiet hours dialog: reads the stored window and re-arms every alarm after a change.
package com.gamenotif.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.AppContainer
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.data.QuietWindow
import java.time.Instant

class QuietHoursViewModel(private val container: AppContainer) : ViewModel() {
    val window: QuietWindow get() = container.quietHours.window

    fun save(window: QuietWindow) = launchLogged(TAG, "save quiet hours") {
        container.saveQuietHours(window, Instant.now())
    }

    companion object {
        private const val TAG = "QuietHoursViewModel"

        val Factory = viewModelFactory {
            initializer { QuietHoursViewModel((this[APPLICATION_KEY] as GameNotifApp).container) }
        }
    }
}
