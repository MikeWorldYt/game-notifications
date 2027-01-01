// Optional per-reminder notification look in the create form; left untouched, reminders notify exactly as before.
package com.gamenotif.app.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.R
import com.gamenotif.app.alarm.NotificationTemplate
import com.gamenotif.app.alarm.TemplateInput
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.core.TaskFactory
import com.gamenotif.core.TemplateCheck
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

@Composable
fun NotificationSection(
    prefs: NotificationPrefs,
    sample: TemplateInput,
    imagePath: String?,
    onChange: (NotificationPrefs) -> Unit,
) {
    // Chips append to whichever template field was focused last.
    var bodyTarget by rememberSaveable { mutableStateOf(false) }
    var showHelp by rememberSaveable { mutableStateOf(false) }
    // Fields keep their own cursor so a chip inserts where the user was typing, not at the end.
    var title by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(prefs.titleTemplate)) }
    var body by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(prefs.bodyTemplate)) }
    val helpLabel = stringResource(R.string.custom_notification_help)
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.custom_notification_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { showHelp = true }) {
                    Text("?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { contentDescription = helpLabel })
                }
            }
            if (showHelp) PlaceholderHelpDialog { showHelp = false }
            SoundPickerRow(prefs, onChange)
            val titleProblem = TemplateCheck.problems(prefs.titleTemplate).firstOrNull()
            val bodyProblem = TemplateCheck.problems(prefs.bodyTemplate).firstOrNull()
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it.limited(NotificationTemplate.TITLE_MAX)
                    onChange(prefs.copy(titleTemplate = title.text))
                },
                label = { Text(stringResource(R.string.custom_notification_field_title)) },
                placeholder = { Text("{task}") },
                isError = titleProblem != null,
                supportingText = titleProblem?.let { { Text(it.text()) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) bodyTarget = false },
            )
            OutlinedTextField(
                value = body,
                onValueChange = {
                    body = it.limited(NotificationTemplate.BODY_MAX)
                    onChange(prefs.copy(bodyTemplate = body.text))
                },
                label = { Text(stringResource(R.string.custom_notification_field_text)) },
                placeholder = { Text("{game}") },
                isError = bodyProblem != null,
                supportingText = bodyProblem?.let { { Text(it.text()) } },
                modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) bodyTarget = true },
            )
            PlaceholderChips { token ->
                if (bodyTarget) {
                    body = body.inserting(token, NotificationTemplate.BODY_MAX)
                    onChange(prefs.copy(bodyTemplate = body.text))
                } else {
                    title = title.inserting(token, NotificationTemplate.TITLE_MAX)
                    onChange(prefs.copy(titleTemplate = title.text))
                }
            }
            NotificationPreview(prefs, sample)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.custom_notification_image), modifier = Modifier.weight(1f))
                Switch(checked = prefs.useBannerImage, onCheckedChange = { onChange(prefs.copy(useBannerImage = it)) })
            }
            TestButton(prefs, sample, imagePath)
        }
    }
}

private fun TextFieldValue.limited(max: Int): TextFieldValue =
    if (text.length <= max) this else copy(text = text.take(max), selection = TextRange(selection.end.coerceAtMost(max)))

private fun TextFieldValue.inserting(token: String, max: Int): TextFieldValue {
    val merged = text.replaceRange(selection.min, selection.max, token)
    return TextFieldValue(merged, TextRange(selection.min + token.length)).limited(max)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceholderChips(onInsert: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("game", "task", "time", "in").forEach { name ->
            AssistChip(onClick = { onInsert("{$name}") }, label = { Text("{$name}") })
        }
    }
}

@Composable
private fun NotificationPreview(prefs: NotificationPrefs, sample: TemplateInput) {
    val values = NotificationTemplate.values(sample, ZoneId.systemDefault())
    Column {
        Text(stringResource(R.string.custom_notification_preview), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            NotificationTemplate.render(prefs.titleTemplate, values, sample.task, NotificationTemplate.TITLE_MAX),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            NotificationTemplate.render(prefs.bodyTemplate, values, sample.game, NotificationTemplate.BODY_MAX),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun TestButton(prefs: NotificationPrefs, sample: TemplateInput, imagePath: String?) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                Toast.makeText(context, R.string.custom_notification_disabled, Toast.LENGTH_SHORT).show()
            } else {
                (context.applicationContext as GameNotifApp).container.notifier.showTest(sample, prefs, imagePath)
            }
        },
    ) { Text(stringResource(R.string.custom_notification_test)) }
}

// Preview values come from the form itself when it is valid, otherwise from a plausible stand-in.
fun TaskForm.notificationSample(context: Context, fallbackName: String, now: Instant): TemplateInput {
    val fireAt = (check(now) as? FormCheck.Valid)?.let { TaskFactory.create("preview", name, game, it.params, now).nextFireAt }
        ?: now.plus(Duration.ofHours(1))
    val lead = Duration.ofMinutes(if (preAlertMinutes > 0) preAlertMinutes else DEFAULT_PRE_ALERT_MINUTES)
    return TemplateInput(
        game.ifBlank { context.getString(R.string.custom_notification_sample_game) },
        name.ifBlank { fallbackName },
        context.getString(type.labelRes()),
        fireAt,
        durationText(context, lead),
    )
}
