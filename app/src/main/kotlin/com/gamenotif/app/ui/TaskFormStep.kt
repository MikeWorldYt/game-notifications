// Create step 3 and the edit screen: the editable form, with the type fixed; editing passes no preset and no game change.
package com.gamenotif.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamenotif.app.data.ImageCrop
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.app.data.catalog.CatalogGame
import com.gamenotif.app.data.catalog.GamePreset
import com.gamenotif.app.data.catalog.GameServer
import com.gamenotif.app.data.catalog.PresetValues
import com.gamenotif.core.TaskType
import java.time.Instant

@Composable
fun TaskFormStep(
    game: CatalogGame?,
    preset: GamePreset?,
    form: TaskForm,
    serverIndex: Int,
    notification: NotificationPrefs,
    imagePath: String?,
    onImagePicked: (Uri) -> Unit,
    onImageFramed: (ImageCrop) -> Unit,
    onImageRemoved: () -> Unit,
    onFormChange: (TaskForm) -> Unit,
    onNotificationChange: (NotificationPrefs) -> Unit,
    onServerChange: (Int) -> Unit,
    onChangeGame: (() -> Unit)?,
    modifier: Modifier = Modifier,
    fixedRate: Boolean = preset?.values is PresetValues.RechargeTo,
    fixedReset: Boolean = preset?.values is PresetValues.ResetAt,
) {
    val title = preset?.title ?: form.type.label()
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FormField("Name", form.name, required = true) { onFormChange(form.copy(name = it)) }
        val hints = preset?.nameHints.orEmpty()
        if (hints.isNotEmpty()) NameHints(hints) { onFormChange(form.copy(name = it)) }
        when {
            onChangeGame == null -> GameRow(form.game, title, null)
            game != null -> GameRow(game.name, title, onChangeGame)
            else -> {
                FormField("Game", form.game) { onFormChange(form.copy(game = it)) }
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
        }
        if (preset != null && !preset.verified) UnverifiedBadge()
        if (preset != null && game != null && game.servers.isNotEmpty() && preset.values.usesServer()) {
            SectionLabel("Server")
            ServerChips(game.servers, serverIndex, onServerChange)
        }
        SectionLabel("Details")
        TaskParamsFields(form, fixedRate, fixedReset, onFormChange)
        PreAlertField(form.preAlertMinutes) { onFormChange(form.copy(preAlertMinutes = it)) }
        ImageSection(game?.name ?: form.game, form.name, form.type.label(), imagePath, onImagePicked, onImageFramed, onImageRemoved)
        NotificationSection(notification, form.notificationSample(title, Instant.now()), imagePath, onNotificationChange)
    }
}

@Composable
private fun GameRow(game: String, title: String, onChange: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val heading = listOf(game.trim(), title).filter { it.isNotEmpty() }.joinToString(" • ")
        Text(heading, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (onChange != null) TextButton(onClick = onChange) { Text("Change game") }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServerChips(servers: List<GameServer>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        servers.forEachIndexed { index, server ->
            FilterChip(selected = index == selected, onClick = { onSelect(index) }, label = { Text(server.label) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NameHints(hints: List<String>, onPick: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        hints.forEach { hint -> AssistChip(onClick = { onPick(hint) }, label = { Text(hint) }) }
    }
}
