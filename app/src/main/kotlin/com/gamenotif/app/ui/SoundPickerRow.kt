// Sound choice through the system ringtone picker, so the app never needs storage access for audio.
package com.gamenotif.app.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import com.gamenotif.app.R
import com.gamenotif.app.alarm.soundTitle
import com.gamenotif.app.data.NotificationPrefs

private const val TAG = "SoundPickerRow"

@Composable
fun SoundPickerRow(prefs: NotificationPrefs, onChange: (NotificationPrefs) -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) onChange(prefs.withPicked(pickedUri(data)))
    }
    val pickerTitle = stringResource(R.string.sound_picker_title)
    val label = remember(prefs.soundUri, prefs.silent) {
        when {
            prefs.silent -> context.getString(R.string.sound_silent)
            prefs.soundUri == null -> context.getString(R.string.sound_default)
            else -> soundTitle(context, Uri.parse(prefs.soundUri)) ?: context.getString(R.string.sound_custom)
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clickable {
                try {
                    launcher.launch(pickerIntent(prefs, pickerTitle))
                } catch (e: ActivityNotFoundException) {
                    Log.w(TAG, "No ringtone picker on this device", e)
                    Toast.makeText(context, R.string.sound_picker_missing, Toast.LENGTH_SHORT).show()
                }
            }
            .padding(vertical = 4.dp),
    ) {
        Text(stringResource(R.string.sound_label), style = MaterialTheme.typography.bodyMedium)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun pickerIntent(prefs: NotificationPrefs, title: String): Intent {
    val existing: Uri? = when {
        prefs.silent -> null
        prefs.soundUri == null -> Settings.System.DEFAULT_NOTIFICATION_URI
        else -> Uri.parse(prefs.soundUri)
    }
    return Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
        .putExtra(
            RingtoneManager.EXTRA_RINGTONE_TYPE,
            RingtoneManager.TYPE_NOTIFICATION or RingtoneManager.TYPE_ALARM or RingtoneManager.TYPE_RINGTONE,
        )
        .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, title)
        .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
        .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
        .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, Settings.System.DEFAULT_NOTIFICATION_URI)
        .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
}

private fun pickedUri(data: Intent): Uri? =
    IntentCompat.getParcelableExtra(data, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)

// The picker returns null for "Silent" and the settings URI for "Default", which maps to the plain channel.
private fun NotificationPrefs.withPicked(uri: Uri?): NotificationPrefs = when (uri) {
    null -> copy(soundUri = null, silent = true)
    Settings.System.DEFAULT_NOTIFICATION_URI -> copy(soundUri = null, silent = false)
    else -> copy(soundUri = uri.toString(), silent = false)
}
