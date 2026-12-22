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
import androidx.compose.ui.unit.dp
import com.gamenotif.app.ui.theme.ActiveGreenDark
import com.gamenotif.app.ui.theme.ActiveGreenLight
import com.gamenotif.app.ui.theme.WaitingAmberDark
import com.gamenotif.app.ui.theme.WaitingAmberLight
import com.gamenotif.core.TaskState

@Composable
fun statusColor(state: TaskState): Color {
    // Dynamic schemes give no dark flag, so the surface brightness decides which hue stays readable.
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (state) {
        TaskState.ACTIVE -> if (dark) ActiveGreenDark else ActiveGreenLight
        TaskState.WAITING -> if (dark) WaitingAmberDark else WaitingAmberLight
        TaskState.COMPLETED -> MaterialTheme.colorScheme.outline
    }
}

@Composable
fun StatusPill(state: TaskState, modifier: Modifier = Modifier) {
    val (label, icon) = statusOf(state)
    Pill(label, icon, statusColor(state), modifier)
}

@Composable
fun DonePill(modifier: Modifier = Modifier) = Pill("Done", Icons.Filled.CheckCircle, statusColor(TaskState.ACTIVE), modifier)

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

private fun statusOf(state: TaskState): Pair<String, ImageVector> = when (state) {
    TaskState.ACTIVE -> "Active" to Icons.Filled.Notifications
    TaskState.WAITING -> "Waiting" to Icons.Filled.DateRange
    TaskState.COMPLETED -> "Done" to Icons.Filled.CheckCircle
}
