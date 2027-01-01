// Notifications group of the settings screen: snooze length and sleep hours, each edited in its own dialog.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gamenotif.app.R
import com.gamenotif.app.data.QuietWindow
import com.gamenotif.app.data.SnoozeSettings
import java.time.format.DateTimeFormatter

private val SLEEP_TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun NotificationSettingsSection(
    snooze: SnoozeSettings,
    quietViewModel: QuietHoursViewModel = viewModel(factory = QuietHoursViewModel.Factory),
) {
    var minutes by remember { mutableStateOf(snooze.minutes) }
    var window by remember { mutableStateOf(quietViewModel.window) }
    var editingSnooze by remember { mutableStateOf(false) }
    var editingSleep by remember { mutableStateOf(false) }

    SettingsSection(stringResource(R.string.settings_notifications), divider = false) {
        val snoozeSummary = stringResource(R.string.settings_snooze_summary, snoozeText(minutes))
        SettingsNavRow(stringResource(R.string.settings_snooze), snoozeSummary, { editingSnooze = true })
        val sleepRow = stringResource(R.string.settings_sleep_summary, sleepSummary(window))
        SettingsNavRow(stringResource(R.string.settings_sleep), sleepRow, { editingSleep = true })
    }

    if (editingSnooze) {
        SnoozeDialog(initial = minutes, onDismiss = { editingSnooze = false }, onConfirm = {
            snooze.minutes = it
            minutes = snooze.minutes
            editingSnooze = false
        })
    }
    if (editingSleep) {
        QuietHoursDialog(onDismiss = { editingSleep = false }, onSaved = { window = it }, viewModel = quietViewModel)
    }
}

@Composable
private fun sleepSummary(window: QuietWindow): String =
    if (!window.enabled || window.start == window.end) stringResource(R.string.state_off)
    else "${window.start.format(SLEEP_TIME_FORMAT)} - ${window.end.format(SLEEP_TIME_FORMAT)}"
