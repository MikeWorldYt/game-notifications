// Lists stored tasks soonest-first and keeps their relative times fresh while on screen.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gamenotif.core.Task
import com.gamenotif.core.TaskCycle
import com.gamenotif.core.TaskState
import kotlinx.coroutines.delay
import java.time.Instant

private const val TICK_MS = 30_000L

// Tasks without a next fire (done or idle) go last, by name.
private val UPCOMING_FIRST = compareBy<Task, Instant?>(nullsLast()) { it.nextFireAt }.thenBy { it.name.lowercase() }

// The one place that decides which cards leave the main list: skipped ones, while their cycle stays done.
private fun isHidden(task: Task, skipped: Set<String>, now: Instant): Boolean =
    task.id in skipped && (task.state == TaskState.COMPLETED || TaskCycle.isDone(task, now))

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    images: Map<String, String>,
    skipped: Set<String>,
    onDelete: (Task) -> Unit,
    onClaim: (Task) -> Unit,
    onSkip: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by produceState(Instant.now()) {
        while (true) {
            delay(TICK_MS)
            value = Instant.now()
        }
    }
    val ordered = remember(tasks, skipped, now) { tasks.filterNot { isHidden(it, skipped, now) }.sortedWith(UPCOMING_FIRST) }
    if (ordered.isEmpty()) {
        EmptyState(modifier)
        return
    }
    val listState = rememberLazyListState()
    val atTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 } }
    // LazyColumn keeps the old first item anchored, so a task restored or added above it would land off-screen.
    LaunchedEffect(ordered.first().id) { if (atTop) listState.scrollToItem(0) }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(ordered, key = { it.id }) { task -> TaskRow(task, images[task.id], now, onDelete, onClaim, onSkip, onEdit, Modifier.animateItem()) }
    }
}

@Composable
private fun EmptyState(modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(
                Icons.Outlined.Notifications,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(20.dp).size(40.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("No reminders yet", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Tap New task to track a daily reset, cooldown, deadline or recharge.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
