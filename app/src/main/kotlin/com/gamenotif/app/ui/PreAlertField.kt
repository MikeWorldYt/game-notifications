// Optional heads-up before each fire, offered as fixed presets so the lead time is always valid.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import java.time.Duration

const val DEFAULT_PRE_ALERT_MINUTES = 15L

val PRE_ALERT_PRESET_MINUTES: List<Long> = listOf(0L, 15L, 60L, 1440L)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreAlertField(selectedMinutes: Long, onSelect: (Long) -> Unit) {
    Text("Remind me before", style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PRE_ALERT_PRESET_MINUTES.forEach { minutes ->
            FilterChip(
                selected = selectedMinutes == minutes,
                onClick = { onSelect(minutes) },
                label = { Text(if (minutes == 0L) "Off" else durationText(Duration.ofMinutes(minutes))) },
            )
        }
    }
}
