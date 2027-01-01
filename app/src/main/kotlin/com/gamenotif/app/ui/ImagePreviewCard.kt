// The home card as it will look when this reminder first notifies, so the form shows the real result.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.core.TaskActions
import com.gamenotif.core.TaskFactory
import com.gamenotif.core.TaskTone
import java.time.Instant

@Composable
fun ImagePreviewCard(game: String, form: TaskForm, imagePath: String?) {
    val now = Instant.now()
    val name = form.name.trim().ifEmpty { stringResource(R.string.image_preview_name) }
    val alert = (form.check(now) as? FormCheck.Valid)?.let {
        TaskActions.atFirstAlert(TaskFactory.create("preview", name, game, it.params, now), now)
    }
    val task = alert?.first
    val at = alert?.second ?: now
    val tone = task?.let { TaskTone.of(it, at, false) } ?: TaskTone.UPCOMING
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Box(Modifier.heightIn(min = 112.dp)) {
            TaskCardContent(game, name, form.type, imagePath, task, at, tone)
            // The shadow keeps the label readable over bright art.
            Text(
                stringResource(R.string.image_preview_label),
                style = MaterialTheme.typography.labelSmall.copy(shadow = Shadow(Color.Black, Offset(0f, 2f), 6f)),
                color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}
