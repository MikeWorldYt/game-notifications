// Status color, label and icon for a task; label and icon always accompany the color for accessibility.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.ui.theme.ActiveGreenDark
import com.gamenotif.app.ui.theme.ActiveGreenLight
import com.gamenotif.app.ui.theme.UpcomingCelesteDark
import com.gamenotif.app.ui.theme.UpcomingCelesteLight
import com.gamenotif.app.ui.theme.WaitingAmberDark
import com.gamenotif.app.ui.theme.WaitingAmberLight
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskTone

@Composable
fun statusColor(tone: TaskTone): Color {
    // Dynamic schemes give no dark flag, so the surface brightness decides which hue stays readable.
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (tone) {
        TaskTone.UPCOMING -> if (dark) UpcomingCelesteDark else UpcomingCelesteLight
        TaskTone.NEAR -> if (dark) WaitingAmberDark else WaitingAmberLight
        TaskTone.OVERDUE -> MaterialTheme.colorScheme.error
        TaskTone.DONE -> if (dark) ActiveGreenDark else ActiveGreenLight
        TaskTone.COMPLETED -> MaterialTheme.colorScheme.outline
    }
}

// Only amber and red recolour the hero text; the other tones keep the normal text colour.
@Composable
fun toneTextColor(tone: TaskTone): Color? =
    if (tone == TaskTone.NEAR || tone == TaskTone.OVERDUE) statusColor(tone) else null

@Composable
fun StatusPill(state: TaskState, modifier: Modifier = Modifier) {
    val (label, icon) = statusOf(state)
    val tone = when (state) {
        TaskState.ACTIVE -> TaskTone.UPCOMING
        TaskState.WAITING -> TaskTone.NEAR
        TaskState.COMPLETED -> TaskTone.COMPLETED
    }
    Pill(stringResource(label), icon, statusColor(tone), modifier)
}

@Composable
private fun Pill(label: String, icon: ImageVector, color: Color, modifier: Modifier) {
    // Opaque tint so the pill stays legible when it sits over a banner.
    val tinted = color.copy(alpha = 0.16f).compositeOver(MaterialTheme.colorScheme.surfaceContainerHigh)
    Surface(shape = CircleShape, color = tinted, modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = color)
            Text(label, style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}

private fun statusOf(state: TaskState): Pair<Int, ImageVector> = when (state) {
    TaskState.ACTIVE -> R.string.state_active to Icons.Filled.Notifications
    TaskState.WAITING -> R.string.state_waiting to Icons.Filled.DateRange
    TaskState.COMPLETED -> R.string.state_done to Icons.Filled.CheckCircle
}
