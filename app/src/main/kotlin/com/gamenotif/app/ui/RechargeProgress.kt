// Recharge meter for a task card: current value, percent of cap and time to target.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gamenotif.core.NextFire
import com.gamenotif.core.TaskParams
import java.time.Duration
import java.time.Instant

@Composable
fun RechargeProgress(p: TaskParams.Recharge, now: Instant) {
    val current = NextFire.rechargeValueAt(p, now)
    val remaining = Duration.between(now, NextFire.rechargeNext(p))
    val eta = if (remaining.isNegative || remaining.isZero) "target reached" else "target reached in ${durationText(remaining)}"
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$current / ${p.cap}", style = MaterialTheme.typography.labelLarge)
            Text(
                "${current * 100 / p.cap}%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
        }
        LinearProgressIndicator(
            progress = { current.toFloat() / p.cap },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )
        Text(eta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
