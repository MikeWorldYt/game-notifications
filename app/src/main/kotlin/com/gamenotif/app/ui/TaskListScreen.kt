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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.core.Task
import com.gamenotif.core.TaskTone
import kotlinx.coroutines.delay
import java.time.Instant

private const val TICK_MS = 30_000L

// Most urgent tone first, so overdue and full cards never hide below ones that are still far away.
private fun urgencyOrder(now: Instant, graced: Set<String>) =
    compareBy<Task> { toneRank(TaskTone.of(it, now, it.id in graced)) }
        .thenBy(nullsLast()) { it.nextFireAt }
        .thenBy { it.name.lowercase() }

private fun toneRank(tone: TaskTone): Int = when (tone) {
    TaskTone.OVERDUE -> 0
    TaskTone.NEAR -> 1
    TaskTone.UPCOMING, TaskTone.DONE -> 2
    TaskTone.COMPLETED -> 3
}

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    images: Map<String, String>,
    skipped: Set<String>,
    graced: Set<String>,
    leaving: Set<String>,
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
    val ordered = remember(tasks, skipped, now, graced) { tasks.filterNot { isHidden(it, skipped) }.sortedWith(urgencyOrder(now, graced)) }
    if (ordered.isEmpty()) {
        EmptyState(modifier)
        return
    }
    val listState = rememberLazyListState()
    val atTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 } }
    // LazyColumn keeps the old first item anchored, so a task restored or added above it would land off-screen.
    LaunchedEffect(ordered.first().id) { if (atTop) listState.scrollToItem(0) }
    val hintId = remember { ordered.first().id }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(ordered, key = { it.id }) { task -> TaskRow(task, images[task.id], now, task.id in graced, task.id in leaving, task.id == hintId, onDelete, onClaim, onSkip, onEdit, Modifier.animateItem()) }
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
        Text(stringResource(R.string.home_empty_title), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
