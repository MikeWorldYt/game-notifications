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
import androidx.compose.ui.unit.dp
import com.gamenotif.app.alarm.NotificationTemplate
import com.gamenotif.app.alarm.TemplateInput
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

private const val EXAMPLE_TEMPLATE = "Time for {task} in {game}!"

@Composable
fun PlaceholderHelpDialog(onDismiss: () -> Unit) {
    val sample = TemplateInput(
        "Genshin Impact",
        "Daily commissions",
        "Daily",
        Instant.parse("2026-01-01T04:00:00Z"),
        durationText(Duration.ofMinutes(15)),
    )
    val values = NotificationTemplate.values(sample, ZoneOffset.UTC)
    val lines = listOf(
        "{game}" to "the game name",
        "{task}" to "the reminder name",
        "{time}" to "when it is due",
        "{in}" to "time left until it is due",
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom notification text") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Placeholders in curly braces are replaced with the reminder's real values.")
                lines.forEach { (token, meaning) ->
                    Text("$token = $meaning, e.g. ${values.getValue(token.trim('{', '}'))}")
                }
                Text("Example", style = MaterialTheme.typography.labelLarge)
                Text("$EXAMPLE_TEMPLATE\n-> ${NotificationTemplate.render(EXAMPLE_TEMPLATE, values, "", NotificationTemplate.BODY_MAX)}")
                Text("Names are case-sensitive: {game} works, {Game} does not.")
                Text("Leave a field empty to use the default text.")
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Got it") } },
    )
}
