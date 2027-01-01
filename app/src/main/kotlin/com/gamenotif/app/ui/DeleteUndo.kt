// Shows the post-action undo snackbar; Material only offers 4 s or 10 s, so the 8 s window is enforced here.
package com.gamenotif.app.ui

import android.util.Log
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.withTimeoutOrNull

private const val UNDO_WINDOW_MS = 8_000L
private const val TAG = "DeleteUndo"

suspend fun SnackbarHostState.showUndo(message: String, undoLabel: String): Boolean {
    // A queued snackbar would burn its window before becoming visible.
    currentSnackbarData?.dismiss()
    val result = withTimeoutOrNull(UNDO_WINDOW_MS) {
        showSnackbar(message, actionLabel = undoLabel, duration = SnackbarDuration.Indefinite)
    }
    if (result != SnackbarResult.ActionPerformed) Log.w(TAG, "Undo not taken for '$message': ${result ?: "timed out"}")
    return result == SnackbarResult.ActionPerformed
}
