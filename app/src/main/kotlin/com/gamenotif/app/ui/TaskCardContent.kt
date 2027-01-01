// The visible body of a task card, shared by the home list and the reminder form preview.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.core.NextFire
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskTone
import com.gamenotif.core.TaskType
import java.time.Instant

private val ACCENT_WIDTH = 5.dp
private const val HEADER_FRACTION = 0.62f

// Without a task (unfinished form) only the heading is drawn.
@Composable
fun BoxScope.TaskCardContent(
    game: String,
    name: String,
    type: TaskType,
    imagePath: String?,
    task: Task?,
    now: Instant,
    tone: TaskTone,
    done: Boolean = false,
) {
    val accent = statusColor(tone)
    TaskBannerBackdrop(game, imagePath)
    TextHalo(MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind { drawRect(accent, size = Size(ACCENT_WIDTH.toPx(), size.height)) }
                .padding(start = 20.dp, top = 12.dp, end = 4.dp, bottom = 16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth(HEADER_FRACTION)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The banner already identifies the game; only games without one need the name.
                    if (bannerFor(game) == null) {
                        Text(
                            game.trim(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    if (task?.state == TaskState.COMPLETED) StatusPill(task.state)
                }
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(type.labelRes()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (task != null) {
                    Spacer(Modifier.height(8.dp))
                    NextFireText(task, now, done, toneTextColor(tone))
                }
            }
            (task?.params as? TaskParams.Recharge)?.let {
                Spacer(Modifier.height(12.dp))
                Box(Modifier.padding(end = 16.dp)) { RechargeProgress(it, now) }
            }
        }
    }
}

@Composable
private fun NextFireText(task: Task, now: Instant, done: Boolean, toneColor: Color?) {
    val context = LocalContext.current
    val at = task.nextFireAt
    val p = task.params
    val full = p is TaskParams.Recharge && task.state != TaskState.COMPLETED && NextFire.rechargeValueAt(p, now) >= p.cap
    if (at == null) {
        FitText(
            stringResource(
                if (task.state == TaskState.COMPLETED) R.string.state_done else if (full) R.string.card_full else R.string.state_waiting,
            ),
            style = MaterialTheme.typography.headlineSmall,
            color = toneColor ?: if (task.state == TaskState.COMPLETED) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
        FullAtText(task, now, full)
        return
    }
    val overdue = !at.isAfter(now)
    FitText(
        when {
            full -> stringResource(R.string.card_full)
            overdue -> stringResource(R.string.card_overdue)
            done -> stringResource(R.string.card_next, relativeText(context, at, now))
            else -> relativeText(context, at, now)
        },
        style = if (done) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium,
        color = when {
            toneColor != null -> toneColor
            done -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onSurface
        },
    )
    if (overdue && p is TaskParams.Recharge && !full) FullAtText(task, now, false) else Text(
        absoluteText(context, at),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun FullAtText(task: Task, now: Instant, full: Boolean) {
    val p = task.params
    if (p !is TaskParams.Recharge || full || task.state == TaskState.COMPLETED) return
    val fullAt = p.currentAt.plusSeconds((p.cap - p.current).coerceAtLeast(0) * p.secondsPerUnit)
    Text(
        stringResource(R.string.card_full_at, relativeText(LocalContext.current, fullAt, now)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
