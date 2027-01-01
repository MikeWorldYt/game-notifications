// Single-line status text that shrinks to fit, since this Compose version has no autoSize.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

private const val SHRINK_STEP = 0.95f
private const val MIN_SCALE = 0.5f

@Composable
fun FitText(text: String, style: TextStyle, color: Color) {
    BoxWithConstraints {
        var scale by remember(text, style, constraints.maxWidth) { mutableFloatStateOf(1f) }
        Text(
            text,
            style = style.copy(fontSize = style.fontSize * scale, lineHeight = style.lineHeight * scale),
            color = color,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { if (it.didOverflowWidth && scale > MIN_SCALE) scale = maxOf(scale * SHRINK_STEP, MIN_SCALE) },
        )
    }
}
