// Optional heads-up before each fire: quick presets, Off, or a custom amount with a unit.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.Duration

const val DEFAULT_PRE_ALERT_MINUTES = 15L

private const val CUSTOM_DEFAULT_MINUTES = 30L
private val PRESET_MINUTES: List<Long> = listOf(5L, 15L, 60L)

private enum class AlertUnit(val label: String, val minutes: Long) {
    MINUTES("minutes", 1L),
    HOURS("hours", 60L),
    DAYS("days", 1440L),
}

private fun unitFor(minutes: Long): AlertUnit =
    AlertUnit.entries.reversed().firstOrNull { minutes > 0 && minutes % it.minutes == 0L } ?: AlertUnit.MINUTES

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreAlertField(selectedMinutes: Long, onSelect: (Long) -> Unit) {
    var custom by rememberSaveable { mutableStateOf(selectedMinutes > 0 && selectedMinutes !in PRESET_MINUTES) }
    var unit by rememberSaveable { mutableStateOf(unitFor(selectedMinutes)) }
    var amount by rememberSaveable { mutableStateOf((selectedMinutes / unit.minutes).toString()) }

    fun pick(minutes: Long) {
        custom = false
        onSelect(minutes)
    }

    Text("Remind me before", style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PRESET_MINUTES.forEach { minutes ->
            FilterChip(
                selected = !custom && selectedMinutes == minutes,
                onClick = { pick(minutes) },
                label = { Text(durationText(Duration.ofMinutes(minutes))) },
            )
        }
        FilterChip(
            selected = custom,
            onClick = {
                custom = true
                unit = unitFor(CUSTOM_DEFAULT_MINUTES)
                amount = (CUSTOM_DEFAULT_MINUTES / unit.minutes).toString()
                onSelect(CUSTOM_DEFAULT_MINUTES)
            },
            label = { Text("Custom") },
        )
        FilterChip(selected = !custom && selectedMinutes == 0L, onClick = { pick(0L) }, label = { Text("Off") })
    }
    if (custom) {
        OutlinedTextField(
            value = amount,
            onValueChange = { text ->
                amount = text.filter(Char::isDigit).take(4)
                onSelect((amount.toLongOrNull() ?: 0L) * unit.minutes)
            },
            label = { Text("Amount") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AlertUnit.entries.forEach { option ->
                FilterChip(
                    selected = unit == option,
                    onClick = {
                        unit = option
                        onSelect((amount.toLongOrNull() ?: 0L) * option.minutes)
                    },
                    label = { Text(option.label) },
                )
            }
        }
    }
}
