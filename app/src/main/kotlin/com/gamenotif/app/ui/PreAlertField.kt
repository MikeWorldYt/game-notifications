// Optional heads-ups before each fire: independent preset toggles plus one custom amount with a unit.
package com.gamenotif.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.gamenotif.app.R
import java.time.Duration

const val DEFAULT_PRE_ALERT_MINUTES = 15L

private const val CUSTOM_DEFAULT_MINUTES = 30L
private const val CUSTOM_CHIP_WEIGHT = 1.7f
private val PRESET_MINUTES: List<Long> = listOf(5L, 15L, 60L)

private enum class AlertUnit(@StringRes val label: Int, val minutes: Long) {
    MINUTES(R.string.unit_minutes, 1L),
    HOURS(R.string.unit_hours, 60L),
    DAYS(R.string.unit_days, 1440L),
}

private fun unitFor(minutes: Long): AlertUnit =
    AlertUnit.entries.reversed().firstOrNull { minutes > 0 && minutes % it.minutes == 0L } ?: AlertUnit.MINUTES

@Composable
fun PreAlertField(selectedMinutes: List<Long>, onSelect: (List<Long>) -> Unit) {
    val initialCustom = selectedMinutes.firstOrNull { it > 0 && it !in PRESET_MINUTES }
    var presets by rememberSaveable { mutableStateOf(selectedMinutes.filter { it in PRESET_MINUTES }) }
    var custom by rememberSaveable { mutableStateOf(initialCustom != null) }
    var unit by rememberSaveable { mutableStateOf(unitFor(initialCustom ?: CUSTOM_DEFAULT_MINUTES)) }
    var amount by rememberSaveable { mutableStateOf(((initialCustom ?: CUSTOM_DEFAULT_MINUTES) / unit.minutes).toString()) }

    val context = LocalContext.current

    fun typed(): Long = if (custom) (amount.toLongOrNull() ?: 0L) * unit.minutes else 0L

    fun publish() = onSelect((presets + typed()).filter { it > 0 }.distinct().sorted())

    SubsectionLabel(stringResource(R.string.pre_alert_label))
    ChipRow {
        PRESET_MINUTES.forEach { minutes ->
            // A custom amount equal to a preset lights its chip, and tapping that chip off clears both.
            val on = minutes in presets || minutes == typed()
            ToggleChip(
                label = durationText(context, Duration.ofMinutes(minutes)),
                selected = on,
                onClick = {
                    if (on && typed() == minutes) custom = false
                    presets = if (on) presets - minutes else presets + minutes
                    publish()
                },
                modifier = Modifier.weight(1f),
            )
        }
        ToggleChip(
            label = stringResource(R.string.pre_alert_custom),
            selected = custom,
            onClick = {
                custom = !custom
                unit = unitFor(CUSTOM_DEFAULT_MINUTES)
                amount = (CUSTOM_DEFAULT_MINUTES / unit.minutes).toString()
                publish()
            },
            modifier = Modifier.weight(CUSTOM_CHIP_WEIGHT),
        )
    }
    if (custom) {
        OutlinedTextField(
            value = amount,
            onValueChange = { text ->
                amount = text.filter(Char::isDigit).take(4)
                publish()
            },
            label = { Text(stringResource(R.string.field_amount)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        ChipRow {
            AlertUnit.entries.forEach { option ->
                ToggleChip(
                    label = stringResource(option.label),
                    selected = unit == option,
                    onClick = {
                        unit = option
                        publish()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
