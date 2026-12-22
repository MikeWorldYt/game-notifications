// Which root screen is shown, and how the layers above the list enter and leave.
package com.gamenotif.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith

private const val ENTER_MS = 280
private const val EXIT_MS = 180

data class Screen(
    val creating: Boolean,
    val editingId: String?,
    val link: String?,
    val accounts: Boolean,
    val settings: Boolean,
    val done: Boolean,
) {
    val isList: Boolean get() = !creating && editingId == null && link == null && !accounts && !settings && !done
}

// The create and edit screens rise over the list and sink back on close, so they read as a sheet-like layer.
fun AnimatedContentTransitionScope<Screen>.screenTransition(): ContentTransform =
    if (!targetState.isList) {
        (fadeIn(tween(ENTER_MS)) + slideInVertically(tween(ENTER_MS)) { it / 8 }) togetherWith fadeOut(tween(EXIT_MS))
    } else {
        (fadeIn(tween(ENTER_MS)) togetherWith (fadeOut(tween(EXIT_MS)) + slideOutVertically(tween(EXIT_MS)) { it / 8 }))
            .apply { targetContentZIndex = -1f }
    }
