// Time group of the settings screen: the zone new custom resets are entered in.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.app.data.ZoneSettings
import java.time.ZoneId

@Composable
fun ZoneSettingsSection(settings: ZoneSettings) {
    var zoneId by remember { mutableStateOf(settings.zoneId) }
    var picking by remember { mutableStateOf(false) }
    val shown = zoneId?.let(::zoneLabel)
        ?: stringResource(R.string.zone_device_current, stringResource(R.string.zone_device), zoneLabel(ZoneId.systemDefault().id))

    SettingsSection(stringResource(R.string.settings_time)) {
        val summary = stringResource(R.string.settings_zone_summary, shown)
        SettingsNavRow(stringResource(R.string.settings_zone), summary, { picking = true })
    }

    if (picking) {
        val pick: (String?) -> Unit = {
            settings.zoneId = it
            zoneId = settings.zoneId
            picking = false
        }
        ZoneSelectDialog(onDismiss = { picking = false }, onSelect = { pick(it) }, onDevice = { pick(null) })
    }
}
