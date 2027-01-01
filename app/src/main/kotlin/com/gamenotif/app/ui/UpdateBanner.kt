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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.update.UpdateState

@Composable
fun UpdateBanner(state: UpdateState, onUpdate: () -> Unit, onLater: () -> Unit) {
    val release = when (state) {
        UpdateState.Idle -> return
        is UpdateState.Available -> state.release
        is UpdateState.Downloading -> state.release
        is UpdateState.Installing -> state.release
        is UpdateState.Failed -> state.release
    }
    val context = LocalContext.current
    val installed = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.update_available_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.update_versions, installed, release.version))
            when (state) {
                is UpdateState.Downloading -> LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
                is UpdateState.Installing -> Text(stringResource(R.string.update_installing))
                is UpdateState.Failed -> {
                    Text(state.message.resolve(context), color = MaterialTheme.colorScheme.error)
                    Buttons(onUpdate, onLater)
                }
                else -> Buttons(onUpdate, onLater)
            }
        }
    }
}

@Composable
private fun Buttons(onUpdate: () -> Unit, onLater: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onLater) { Text(stringResource(R.string.update_later)) }
        TextButton(onClick = onUpdate) { Text(stringResource(R.string.update_action)) }
    }
}
