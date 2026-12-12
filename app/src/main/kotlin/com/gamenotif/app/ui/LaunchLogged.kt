// Shared by view models so background failures are logged instead of crashing or vanishing.
package com.gamenotif.app.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

fun ViewModel.launchLogged(tag: String, action: String, block: suspend () -> Unit) {
    viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Failed to $action", e)
        }
    }
}
