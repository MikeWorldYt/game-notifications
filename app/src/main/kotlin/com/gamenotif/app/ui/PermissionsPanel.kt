// Guides the user to grant what alarms need; Android 12+ and OEM battery savers block them otherwise.
package com.gamenotif.app.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R

private const val TAG = "PermissionsPanel"
private const val PREFS = "permissions_ui"
private const val KEY_BATTERY_DISMISSED = "battery_dismissed"

@Composable
fun PermissionsPanel(status: PermissionStatus, onChanged: () -> Unit) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // Once denied twice the system stops asking, so fall back to the settings screen.
        if (!granted) context.openSettings(notificationSettingsIntent(context))
        onChanged()
    }
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var batteryDismissed by remember { mutableStateOf(prefs.getBoolean(KEY_BATTERY_DISMISSED, false)) }
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!status.notifications) {
            PermissionCard(
                stringResource(R.string.permission_notifications_title),
                stringResource(R.string.permission_notifications_body),
                stringResource(R.string.permission_allow),
                ButtonStyle.Primary,
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    context.openSettings(notificationSettingsIntent(context))
                }
            }
        }
        if (!status.exactAlarms) {
            PermissionCard(
                stringResource(R.string.permission_alarms_title),
                stringResource(R.string.permission_alarms_body),
                stringResource(R.string.permission_open_settings),
                ButtonStyle.Tonal,
            ) {
                context.openSettings(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri(context)))
            }
        }
        if (!status.batteryUnrestricted && !batteryDismissed) {
            PermissionCard(
                stringResource(R.string.permission_battery_title),
                stringResource(R.string.permission_battery_body),
                stringResource(R.string.permission_exclude),
                ButtonStyle.Outlined,
                onDismiss = {
                    prefs.edit().putBoolean(KEY_BATTERY_DISMISSED, true).apply()
                    batteryDismissed = true
                },
            ) {
                context.openSettings(batteryExemptionIntent(context))
            }
        }
    }
}

private enum class ButtonStyle { Primary, Tonal, Outlined }

@Composable
private fun PermissionCard(
    title: String,
    body: String,
    action: String,
    style: ButtonStyle,
    onDismiss: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (style) {
                    ButtonStyle.Primary -> Button(onClick = onClick) { Text(action) }
                    ButtonStyle.Tonal -> FilledTonalButton(onClick = onClick) { Text(action) }
                    ButtonStyle.Outlined -> OutlinedButton(onClick = onClick) { Text(action) }
                }
                if (onDismiss != null) TextButton(onClick = onDismiss) { Text(stringResource(R.string.permission_dismiss)) }
            }
        }
    }
}

private fun packageUri(context: Context): Uri = Uri.parse("package:${context.packageName}")

private fun notificationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

// Reliable alarms are this app's core function, which is the allowed use of this request.
@SuppressLint("BatteryLife")
private fun batteryExemptionIntent(context: Context): Intent =
    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri(context))

private fun Context.openSettings(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Log.w(TAG, "No screen for ${intent.action}, opening app details", e)
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(this)))
    }
}
