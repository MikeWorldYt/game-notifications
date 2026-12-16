// Updates toggle and manual check, shown inside the settings dialog.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun UpdateSettingsSection(viewModel: UpdateViewModel) {
    var enabled by remember { mutableStateOf(viewModel.enabled) }
    val status by viewModel.status.collectAsState()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Check for updates", Modifier.weight(1f))
        Switch(checked = enabled, onCheckedChange = {
            enabled = it
            viewModel.enabled = it
        })
    }
    TextButton(onClick = viewModel::checkNow) { Text("Check now") }
    if (status.isNotEmpty()) Text(status)
}
