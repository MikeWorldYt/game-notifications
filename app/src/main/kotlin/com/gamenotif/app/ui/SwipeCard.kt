// Swipe wrapper for task cards: left deletes, right skips; the undo snackbar is handled by the caller.
package com.gamenotif.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R

private const val SWIPE_THRESHOLD = 0.4f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeCard(
    onDelete: () -> Unit,
    onSkip: () -> Unit,
    leaving: Boolean,
    staysOnSkip: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    // Plain remember: the saveable variant could bring back a dismissed state for a restored task.
    val state = remember {
        SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, density, positionalThreshold = { it * SWIPE_THRESHOLD })
    }
    val currentOnDelete by rememberUpdatedState(onDelete)
    val currentOnSkip by rememberUpdatedState(onSkip)
    val currentLeaving by rememberUpdatedState(leaving)
    val currentStaysOnSkip by rememberUpdatedState(staysOnSkip)
    var wasLeaving by remember { mutableStateOf(false) }
    // An automatic exit reuses the swipe slide but the view model hides the task itself, so no Skipped snackbar.
    LaunchedEffect(leaving) {
        if (leaving) {
            wasLeaving = true
            state.dismiss(SwipeToDismissBoxValue.StartToEnd)
        } else if (wasLeaving) {
            wasLeaving = false
            state.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
    // Acting once the swipe settles, because confirmValueChange can fire more than once per gesture.
    LaunchedEffect(state.currentValue) {
        when (state.currentValue) {
            SwipeToDismissBoxValue.EndToStart -> currentOnDelete()
            SwipeToDismissBoxValue.StartToEnd -> if (!currentLeaving) {
                currentOnSkip()
                // A recurring card slides back as the next cycle's card instead of leaving the list.
                if (currentStaysOnSkip) state.reset()
            }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {
            val skipping = state.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            val container = if (skipping) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
            val onContainer = if (skipping) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(container)
                    .padding(horizontal = 24.dp),
                contentAlignment = if (skipping) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                if (skipping) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = onContainer)
                        Text(stringResource(R.string.card_skip), color = onContainer, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = onContainer)
                }
            }
        },
    ) { content() }
}
