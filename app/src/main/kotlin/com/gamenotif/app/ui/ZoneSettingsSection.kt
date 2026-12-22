// Time group of the settings screen: the zone new custom resets are entered in.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gamenotif.app.data.ZoneSettings
import java.time.ZoneId

@Composable
fun ZoneSettingsSection(settings: ZoneSettings) {
    var zoneId by remember { mutableStateOf(settings.zoneId) }
    var picking by remember { mutableStateOf(false) }
    val shown = zoneId?.let(::zoneLabel) ?: "$DEVICE_ZONE_LABEL (${zoneLabel(ZoneId.systemDefault().id)})"

    SettingsSection("Time") {
        SettingsNavRow("Time zone", "$shown\nUsed for the reset time of new custom reminders", { picking = true })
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
