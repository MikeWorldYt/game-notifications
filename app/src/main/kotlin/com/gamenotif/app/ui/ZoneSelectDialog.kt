// Searchable list over every available zone id, so the stored zone always parses.
package com.gamenotif.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R

@Composable
fun ZoneSelectDialog(onDismiss: () -> Unit, onSelect: (String) -> Unit, onDevice: (() -> Unit)? = null) {
    var query by remember { mutableStateOf("") }
    // Zone ids use underscores, so "mexico city" should still match.
    val matches = remember(query) {
        val needle = query.trim().replace(' ', '_')
        AVAILABLE_ZONES.filter { it.contains(needle, ignoreCase = true) || zoneLabel(it).contains(query.trim(), ignoreCase = true) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
        title = { Text(stringResource(R.string.settings_zone)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.zone_search)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (matches.isEmpty()) Text(stringResource(R.string.zone_no_match), Modifier.padding(vertical = 12.dp))
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    if (onDevice != null && query.isBlank()) {
                        item {
                            Text(
                                text = stringResource(R.string.zone_device),
                                modifier = Modifier.fillMaxWidth().clickable { onDevice() }.padding(vertical = 12.dp),
                            )
                        }
                    }
                    items(matches) { id ->
                        Text(
                            text = zoneLabel(id),
                            modifier = Modifier.fillMaxWidth().clickable { onSelect(id) }.padding(vertical = 12.dp),
                        )
                    }
                }
            }
        },
    )
}
