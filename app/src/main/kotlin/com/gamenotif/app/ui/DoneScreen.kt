// Lists every done reminder, including skipped ones hidden from home, so they can be reviewed or brought back.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.core.Task
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

private const val TICK_MS = 30_000L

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
    DoneScreen(
        tasks = tasks,
        images = images,
        skipped = skipped,
        snackbarHostState = snackbarHostState,
        onShow = viewModel::unskip,
        onDelete = { task ->
            viewModel.delete(task.id)
            scope.launch {
                if (snackbarHostState.showUndo("Task deleted")) viewModel.restore(task) else viewModel.purgeImage(task.id)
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
                title = { Text("Done") },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
            )
            if (done.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nothing done yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(done, key = { it.id }) { task ->
                        DoneRow(task, images[task.id], task.id in skipped, onShow, onDelete, onEdit, Modifier)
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
        Box {
            TaskBannerBackdrop(task.game, imagePath, cardColor)
            Column(Modifier.padding(start = 20.dp, top = 12.dp, end = 4.dp, bottom = 8.dp)) {
                Text(task.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth(0.62f))
                if (hiddenFromHome) TextButton(onClick = { onShow(task.id) }) { Text("Show in list") }
            }
            IconButton(onClick = { onDelete(task) }, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete ${task.name}", tint = Color.White)
            }
        }
    }
}
