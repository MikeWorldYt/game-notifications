// Shared pieces of the settings screen so every section has the same label, row height and spacing.
package com.gamenotif.app.ui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamenotif.app.l10n.appLocale
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val SETTINGS_TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

val SettingsRowModifier = Modifier.heightIn(min = 56.dp)

fun settingsTimeText(context: Context, epochMillis: Long): String =
    SETTINGS_TIME_FORMAT.withLocale(context.appLocale).format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))

@Composable
fun SettingsSection(title: String, divider: Boolean = true, content: @Composable () -> Unit) {
    if (divider) HorizontalDivider()
    SectionTitle(title, Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp))
    content()
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = modifier)
}

@Composable
fun SettingsNavRow(title: String, summary: String?, onClick: () -> Unit, chevron: Boolean = false) {
    ListItem(
        modifier = SettingsRowModifier.clickable(onClick = onClick),
        headlineContent = { Text(title) },
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = if (chevron) {
            { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) }
        } else {
            null
        },
    )
}
