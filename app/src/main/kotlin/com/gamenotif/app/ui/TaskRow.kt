// One task card: game banner fade, status accent, countdown as the hero, tap to edit, swipe left to delete, right to skip.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.core.Task
import com.gamenotif.core.TaskCycle
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskTone
import com.gamenotif.core.TaskType
import java.time.Instant

@Composable
fun TaskRow(
    task: Task,
    imagePath: String?,
    now: Instant,
    graced: Boolean,
    leaving: Boolean,
    onDelete: (Task) -> Unit,
    onClaim: (Task) -> Unit,
    onSkip: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val delete = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onDelete(task)
    }
    // The next occurrence of a reset or cooldown does not exist yet, so it cannot be marked done early.
    val locked = (task.params is TaskParams.Reset || task.params is TaskParams.Cooldown) && TaskCycle.isDone(task, now)
    val skip = {
        if (!locked) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onSkip(task)
        }
    }
    val claim = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onClaim(task)
    }
    val done = graced && TaskCycle.isDone(task, now)
    val tone = TaskTone.of(task, now, graced)
    val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val editLabel = stringResource(R.string.card_edit, task.name)
    SwipeCard(onDelete = delete, onSkip = skip, leaving = leaving, staysOnSkip = task.params !is TaskParams.Deadline, modifier = modifier) {
        Card(
            onClick = { onEdit(task) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = editLabel },
            colors = CardDefaults.cardColors(containerColor = cardColor),
        ) {
            Box {
                TaskCardContent(task.game, task.name, TaskType.of(task.params), imagePath, task, now, tone, done)
                Row(Modifier.align(Alignment.TopEnd)) {
                    if (done) {
                        IconButton(onClick = {}, enabled = false) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.card_done_this_cycle), tint = statusColor(TaskTone.DONE))
                        }
                    } else if (task.state != TaskState.COMPLETED) {
                        IconButton(onClick = claim, enabled = !locked) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = stringResource(R.string.card_mark_done), tint = Color.White.copy(alpha = if (locked) 0.35f else 1f))
                        }
                    }
                    IconButton(onClick = delete) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.card_delete, task.name), tint = Color.White)
                    }
                }
            }
        }
    }
}
