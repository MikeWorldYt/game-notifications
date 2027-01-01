// Lists finished one-off reminders and recurring ones done this cycle (whose next-cycle card stays on home), so they can be undone.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.app.R
import com.gamenotif.core.Task
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

private const val TICK_MS = 30_000L
private const val NAME_FRACTION = 0.55f
private val ROW_MIN_HEIGHT = 80.dp

@Composable
fun DoneRoute(
    viewModel: TasksViewModel,
    snackbarHostState: SnackbarHostState,
    onEdit: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val images by viewModel.images.collectAsStateWithLifecycle()
    val skipped by viewModel.skipped.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val deletedText = stringResource(R.string.snackbar_task_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    DoneScreen(
        tasks = tasks,
        images = images,
        skipped = skipped,
        snackbarHostState = snackbarHostState,
        onShow = viewModel::unskip,
        onReopen = { viewModel.reopen(it.id) },
        onDelete = { task ->
            viewModel.delete(task.id)
            scope.launch {
                if (snackbarHostState.showUndo(deletedText, undoLabel)) viewModel.restore(task) else viewModel.purgeImage(task.id)
            }
        },
        onEdit = { task ->
            snackbarHostState.currentSnackbarData?.dismiss()
            onEdit(task.id)
        },
        onClose = onClose,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DoneScreen(
    tasks: List<Task>,
    images: Map<String, String>,
    skipped: Set<String>,
    snackbarHostState: SnackbarHostState,
    onShow: (String) -> Unit,
    onReopen: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier,
) {
    BackHandler(onBack = onClose)
    val now by produceState(Instant.now()) {
        while (true) {
            delay(TICK_MS)
            value = Instant.now()
        }
    }
    val done = remember(tasks, now) { tasks.filter { isDone(it, now) }.sortedBy { it.name.lowercase() } }
    Box(modifier) {
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                windowInsets = WindowInsets(0),
                title = { Text(stringResource(R.string.done_title)) },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
            )
            if (done.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.done_empty), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(done, key = { it.id }) { task ->
                        DoneRow(task, images[task.id], isHidden(task, skipped), onShow, onReopen, onDelete, onEdit, Modifier)
                    }
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun DoneRow(
    task: Task,
    imagePath: String?,
    hiddenFromHome: Boolean,
    onShow: (String) -> Unit,
    onReopen: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    modifier: Modifier,
) {
    val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Card(
        onClick = { onEdit(task) },
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor),
    ) {
        // fillMaxWidth: a wrapping Box would shrink the banner backdrop (matchParentSize) to the text width.
        Box(Modifier.fillMaxWidth().heightIn(min = ROW_MIN_HEIGHT)) {
            TaskBannerBackdrop(task.game, imagePath)
            TextHalo(cardColor) {
                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(NAME_FRACTION)
                        .padding(start = 20.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Text(task.name, style = MaterialTheme.typography.titleMedium)
                    task.lastCompletedAt?.let {
                        Text(stringResource(R.string.done_at, absoluteText(LocalContext.current, it)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (hiddenFromHome) TextButton(onClick = { onShow(task.id) }) { Text(stringResource(R.string.done_show)) }
                }
            }
            Row(Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) {
                IconButton(onClick = { onReopen(task) }) {
                    OverlayIcon(Icons.Outlined.Refresh, stringResource(R.string.done_reopen), Color.White)
                }
                IconButton(onClick = { onDelete(task) }) {
                    OverlayIcon(Icons.Outlined.Delete, stringResource(R.string.card_delete, task.name), Color.White)
                }
            }
        }
    }
}
