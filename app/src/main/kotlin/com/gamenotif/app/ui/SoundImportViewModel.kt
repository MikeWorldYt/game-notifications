// Runs a sound import outside the dialog, so a rotation neither restarts nor loses it.
package com.gamenotif.app.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.R
import com.gamenotif.app.data.ReminderSoundStore
import com.gamenotif.app.data.SoundImportException
import com.gamenotif.app.l10n.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SoundImport {
    data object Idle : SoundImport
    data class Busy(val progress: Float?) : SoundImport
    data class Done(val uri: String) : SoundImport
    data class Failed(val message: UiText) : SoundImport
}

class SoundImportViewModel(private val sounds: ReminderSoundStore) : ViewModel() {
    private val mutableState = MutableStateFlow<SoundImport>(SoundImport.Idle)
    val state = mutableState.asStateFlow()
    private var job: Job? = null

    fun importFile(uri: Uri) = start { sounds.importFile(uri, it) }

    fun download(link: String) = start { sounds.importLink(link, it) }

    fun reset() {
        job?.cancel()
        mutableState.value = SoundImport.Idle
    }

    // Hands a finished import out once, so a recreated dialog cannot apply it again.
    fun consumeResult(): String? {
        val done = mutableState.value as? SoundImport.Done ?: return null
        mutableState.value = SoundImport.Idle
        return done.uri
    }

    private fun start(import: suspend ((Float?) -> Unit) -> String) {
        job?.cancel()
        mutableState.value = SoundImport.Busy(null)
        job = viewModelScope.launch {
            mutableState.value = try {
                SoundImport.Done(import(::report))
            } catch (e: CancellationException) {
                throw e
            } catch (e: SoundImportException) {
                Log.w(TAG, "Sound import rejected", e)
                SoundImport.Failed(e.text)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import sound", e)
                SoundImport.Failed(UiText(R.string.sound_error_read))
            }
        }
    }

    // A late report from a cancelled import must not bring the progress bar back.
    private fun report(progress: Float?) =
        mutableState.update { if (it is SoundImport.Busy) SoundImport.Busy(progress) else it }

    companion object {
        private const val TAG = "SoundImportViewModel"

        val Factory = viewModelFactory {
            initializer { SoundImportViewModel((this[APPLICATION_KEY] as GameNotifApp).container.sounds) }
        }
    }
}
