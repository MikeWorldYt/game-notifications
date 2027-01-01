// Updates group of the settings screen: auto-check toggle, installed version, manual check and the update action.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.app.R
import com.gamenotif.app.update.UpdateState

@Composable
fun UpdateSettingsSection(viewModel: UpdateViewModel) {
    var enabled by remember { mutableStateOf(viewModel.enabled) }
    val status by viewModel.status.collectAsStateWithLifecycle()
    val checking by viewModel.checking.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Read again whenever a check starts or ends, since the timestamp lives in prefs, not in a flow.
    val lastCheckAt = remember(checking, status) { viewModel.lastCheckAt }
    val context = LocalContext.current
    val result = status?.takeIf { !checking }?.resolve(context)
    val lastChecked = if (lastCheckAt > 0) {
        stringResource(R.string.update_last_checked, settingsTimeText(context, lastCheckAt))
    } else {
        stringResource(R.string.update_never_checked)
    }

    SettingsSection(stringResource(R.string.update_section)) {
        ListItem(
            modifier = SettingsRowModifier,
            headlineContent = { Text(stringResource(R.string.update_auto)) },
            trailingContent = {
                Switch(checked = enabled, onCheckedChange = {
                    enabled = it
                    viewModel.enabled = it
                })
            },
        )
        ListItem(
            modifier = SettingsRowModifier,
            headlineContent = { Text(stringResource(R.string.settings_version, viewModel.installedVersion)) },
            supportingContent = { Text(listOfNotNull(result, lastChecked).joinToString("\n")) },
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (checking) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    TextButton(onClick = viewModel::checkNow, enabled = !checking) { Text(stringResource(R.string.update_check_now)) }
                }
            },
        )
        UpdateAction(state, viewModel::update)
    }
}

@Composable
private fun UpdateAction(state: UpdateState, onUpdate: () -> Unit) {
    val modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    when (state) {
        is UpdateState.Available -> Button(onClick = onUpdate, modifier = modifier) { Text(stringResource(R.string.update_to, state.release.version)) }
        is UpdateState.Failed -> {
            Text(state.message.resolve(LocalContext.current), Modifier.padding(horizontal = 16.dp))
            Button(onClick = onUpdate, modifier = modifier) { Text(stringResource(R.string.update_to, state.release.version)) }
        }
        is UpdateState.Downloading -> LinearProgressIndicator(progress = { state.progress }, modifier = modifier)
        is UpdateState.Installing -> Text(stringResource(R.string.update_installing), Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        UpdateState.Idle -> Unit
    }
}
