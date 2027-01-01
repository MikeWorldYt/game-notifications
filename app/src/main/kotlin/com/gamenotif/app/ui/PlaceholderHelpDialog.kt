// Explains the {placeholders} usable in notification text, with sample values from the real renderer.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.alarm.NotificationTemplate
import com.gamenotif.app.alarm.TemplateInput
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

@Composable
fun PlaceholderHelpDialog(onDismiss: () -> Unit) {
    val sample = TemplateInput(
        "Genshin Impact",
        stringResource(R.string.help_sample_task),
        stringResource(R.string.type_reset),
        Instant.parse("2026-01-01T04:00:00Z"),
        durationText(LocalContext.current, Duration.ofMinutes(15)),
    )
    val example = stringResource(R.string.help_example_template)
    val values = NotificationTemplate.values(sample, ZoneOffset.UTC)
    val lines = listOf(
        "{game}" to stringResource(R.string.help_game),
        "{task}" to stringResource(R.string.help_task),
        "{time}" to stringResource(R.string.help_time),
        "{in}" to stringResource(R.string.help_in),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.help_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.help_intro))
                lines.forEach { (token, meaning) ->
                    Text(stringResource(R.string.help_line, token, meaning, values.getValue(token.trim('{', '}'))))
                }
                Text(stringResource(R.string.help_example), style = MaterialTheme.typography.labelLarge)
                Text("$example\n-> ${NotificationTemplate.render(example, values, "", NotificationTemplate.BODY_MAX)}")
                Text(stringResource(R.string.help_case))
                Text(stringResource(R.string.help_empty))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.help_close)) } },
    )
}
