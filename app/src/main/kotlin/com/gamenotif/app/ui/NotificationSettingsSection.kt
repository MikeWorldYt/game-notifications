// Notifications group of the settings screen: snooze length and sleep hours, each edited in its own dialog.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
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

    SettingsSection("Notifications", divider = false) {
        SettingsNavRow("Snooze for", "${snoozeText(minutes)}\nUsed when you tap Snooze on a reminder", { editingSnooze = true })
        SettingsNavRow("Sleep hours", "${sleepSummary(window)}\nReminders stay silent so you can sleep", { editingSleep = true })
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

private fun sleepSummary(window: QuietWindow): String =
    if (!window.enabled || window.start == window.end) "Off"
    else "${window.start.format(SLEEP_TIME_FORMAT)} - ${window.end.format(SLEEP_TIME_FORMAT)}"
