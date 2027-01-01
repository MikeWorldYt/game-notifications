// General group of the settings screen: the language of the app, independent of the device language.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.app.data.AppLanguage
import com.gamenotif.app.data.LanguageSettings

@Composable
fun LanguageSettingsSection(settings: LanguageSettings, onSelect: (AppLanguage) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    val current = settings.language

    SettingsSection(stringResource(R.string.settings_general)) {
        SettingsNavRow(stringResource(R.string.settings_language), stringResource(current.label), { picking = true })
    }

    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.settings_language)) },
            text = {
                Column {
                    AppLanguage.entries.forEach { language ->
                        RadioRow(stringResource(language.label), selected = language == current) {
                            picking = false
                            if (language != current) onSelect(language)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
