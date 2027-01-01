// Plays the one-time slide that teaches swipe-to-done on the first card after launch.
package com.gamenotif.app.ui

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

private const val START_DELAY_MS = 700L
private const val HOLD_MS = 350L
private const val SLIDE_MS = 500
private const val SLIDE_FRACTION = 0.28f

// Process-wide, so navigation, rotation and reordering never replay it.
private var played = false

// The offset is a fraction of the card width and never touches the dismiss state, so no action can fire.
class SwipeHintState(val offset: Animatable<Float, *>, val touchModifier: Modifier)

@Composable
fun rememberSwipeHint(enabled: Boolean): SwipeHintState {
    val context = LocalContext.current
    val offset = remember { Animatable(0f) }
    var touched by remember { mutableStateOf(false) }
    LaunchedEffect(enabled, touched) {
        if (!enabled || touched || played) {
            offset.snapTo(0f)
            return@LaunchedEffect
        }
        delay(START_DELAY_MS)
        played = true
        if (Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f) return@LaunchedEffect
        offset.animateTo(SLIDE_FRACTION, tween(SLIDE_MS, easing = FastOutSlowInEasing))
        delay(HOLD_MS)
        offset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
    }
    val touchModifier = if (!enabled) {
        Modifier
    } else {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                played = true
                touched = true
            }
        }
    }
    return SwipeHintState(offset, touchModifier)
}
