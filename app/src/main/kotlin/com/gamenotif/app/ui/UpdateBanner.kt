// Home banner announcing a newer release, with download progress and failure text.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamenotif.app.update.ReleaseInfo
import com.gamenotif.app.update.UpdateState

private const val NOTES_LIMIT = 200

@Composable
fun UpdateBanner(state: UpdateState, onUpdate: () -> Unit, onLater: () -> Unit) {
    val release = when (state) {
        UpdateState.Idle -> return
        is UpdateState.Available -> state.release
        is UpdateState.Downloading -> state.release
        is UpdateState.Installing -> state.release
        is UpdateState.Failed -> state.release
    }
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Update ${release.version} available", style = MaterialTheme.typography.titleMedium)
            Notes(release)
            when (state) {
                is UpdateState.Downloading -> LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
                is UpdateState.Installing -> Text("Installing...")
                is UpdateState.Failed -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Buttons(onUpdate, onLater)
                }
                else -> Buttons(onUpdate, onLater)
            }
        }
    }
}

@Composable
private fun Notes(release: ReleaseInfo) {
    if (release.notes.isEmpty()) return
    val summary = if (release.notes.length > NOTES_LIMIT) release.notes.take(NOTES_LIMIT).trimEnd() + "..." else release.notes
    Text(summary, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun Buttons(onUpdate: () -> Unit, onLater: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onLater) { Text("Later") }
        TextButton(onClick = onUpdate) { Text("Update") }
    }
}
