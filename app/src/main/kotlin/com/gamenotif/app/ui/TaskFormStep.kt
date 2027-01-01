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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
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
    val context = LocalContext.current
    val kind = stringResource(form.type.labelRes())
    val title = preset?.let { stringResource(it.title) } ?: kind
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (onChangeGame == null) {
                SectionTitle(gameHeading(form.game, title), Modifier.align(Alignment.CenterHorizontally))
            }
            FormField(stringResource(R.string.field_name), form.name, required = true) { onFormChange(form.copy(name = it)) }
            val hints = preset?.nameHints.orEmpty()
            if (hints.isNotEmpty()) NameHints(hints) { onFormChange(form.copy(name = it)) }
            when {
                onChangeGame == null -> Unit
                game != null -> GameRow(game.name, title, onChangeGame)
                else -> {
                    FormField(stringResource(R.string.field_game), form.game) { onFormChange(form.copy(game = it)) }
                    GameRow("", title, null)
                }
            }
        }
        FormSection(stringResource(R.string.form_details)) {
            if (preset != null && game != null && game.servers.isNotEmpty() && preset.values.usesServer()) {
                SubsectionLabel(stringResource(R.string.form_server))
                ServerChips(game.servers, serverIndex, onServerChange)
            }
            TaskParamsFields(form, fixedReset, onFormChange)
            PreAlertField(form.preAlertMinutes) { onFormChange(form.copy(preAlertMinutes = it)) }
            if (form.type == TaskType.RECHARGE) RechargeGameFields(form, fixedRate, onFormChange)
        }
        ImageSection(game?.name ?: form.game, form.name, kind, imagePath, onImagePicked, onImageFramed, onImageRemoved)
        val sample = form.notificationSample(context, title, Instant.now())
        NotificationSection(notification, sample, imagePath, onNotificationChange)
    }
}

private fun gameHeading(game: String, title: String): String =
    listOf(game.trim(), title).filter { it.isNotEmpty() }.joinToString(" • ")

@Composable
private fun GameRow(game: String, title: String, onChange: (() -> Unit)?) {
    Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            gameHeading(game, title),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (onChange != null) TextButton(onClick = onChange) { Text(stringResource(R.string.form_change_game)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServerChips(servers: List<GameServer>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        servers.forEachIndexed { index, server ->
            FilterChip(selected = index == selected, onClick = { onSelect(index) }, label = { Text(stringResource(server.label)) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NameHints(hints: List<Int>, onPick: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        hints.forEach { res ->
            val hint = stringResource(res)
            AssistChip(onClick = { onPick(hint) }, label = { Text(hint) })
        }
    }
}
