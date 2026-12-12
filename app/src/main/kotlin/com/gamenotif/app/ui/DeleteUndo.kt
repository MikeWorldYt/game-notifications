// Shows the post-action undo snackbar; Material only offers 4 s or 10 s, so the 8 s window is enforced here.
package com.gamenotif.app.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.withTimeoutOrNull

private const val UNDO_WINDOW_MS = 8_000L

suspend fun SnackbarHostState.showUndo(message: String): Boolean {
    // A queued snackbar would burn its window before becoming visible.
    currentSnackbarData?.dismiss()
    val result = withTimeoutOrNull(UNDO_WINDOW_MS) {
        showSnackbar(message, actionLabel = "Undo", duration = SnackbarDuration.Indefinite)
    }
    return result == SnackbarResult.ActionPerformed
}
