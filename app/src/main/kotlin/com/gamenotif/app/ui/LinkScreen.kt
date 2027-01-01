// Optional account link (HoYoLAB, SKPORT): the user signs in on the official site so recharge reminders start from the real in-game value.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkScreen(viewModel: LinkViewModel, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val texts = viewModel.texts
    val context = LocalContext.current
    var signingIn by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.reload() }
    BackHandler(enabled = !signingIn, onBack = onClose)

    Column(modifier) {
        if (signingIn) {
            LoginWebView(
                viewModel.login,
                stringResource(texts.signInHint),
                onCredential = {
                    signingIn = false
                    viewModel.connect(it)
                },
                onCancel = { signingIn = false },
            )
            return@Column
        }
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text(texts.title) },
            navigationIcon = {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
            },
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(texts.description), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(texts.notice), style = MaterialTheme.typography.bodySmall)
            if (state.hasSecret) {
                Text(stringResource(R.string.account_connected), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    if (state.lastSyncAt > 0) {
                        stringResource(R.string.sync_last, settingsTimeText(context, state.lastSyncAt))
                    } else {
                        stringResource(R.string.link_not_synced)
                    },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(texts.toggle), Modifier.weight(1f))
                    Switch(checked = state.enabled, onCheckedChange = viewModel::setEnabled)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.syncNow() }, enabled = !state.busy) { Text(stringResource(R.string.sync_now)) }
                    OutlinedButton(onClick = viewModel::disconnect, enabled = !state.busy) { Text(stringResource(R.string.link_disconnect)) }
                }
            } else {
                Button(onClick = { signingIn = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.link_connect))
                }
                Text(stringResource(texts.signInHint), style = MaterialTheme.typography.bodySmall)
            }
            if (state.busy) Text(stringResource(texts.busy))
            state.status?.let { Text(it.resolve(context)) }
            LinkAdvanced(texts, onSave = viewModel::saveSecret)
        }
    }
}
