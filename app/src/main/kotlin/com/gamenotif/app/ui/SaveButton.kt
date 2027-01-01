// Top-bar Save action shared by the create and edit screens.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TemplateCheck
import java.time.Instant

@Composable
fun SaveButton(
    form: TaskForm,
    notification: NotificationPrefs,
    imagePath: String?,
    onSave: (String, String, TaskParams, NotificationPrefs, String?) -> Unit,
) {
    Button(
        modifier = Modifier.padding(end = 8.dp),
        onClick = {
            // Re-checked at tap time because a deadline can slip into the past while the form is open.
            when (val result = form.check(Instant.now())) {
                is FormCheck.Valid -> onSave(form.name.trim(), form.game.trim(), result.params, notification, imagePath)
                is FormCheck.Invalid -> Unit
            }
        },
        enabled = form.check(Instant.now()) is FormCheck.Valid &&
            TemplateCheck.problems(notification.titleTemplate).isEmpty() &&
            TemplateCheck.problems(notification.bodyTemplate).isEmpty(),
    ) { Text(stringResource(R.string.action_save)) }
}
