// Framer overlay: ghosts what the card hides behind its text and outlines the zone that shows.
package com.gamenotif.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

internal fun DrawScope.drawZoneGuide(cardColor: Color, outline: Color) {
    drawRect(cutBrush(size, 0f to cardColor.copy(alpha = 0.75f), 0.5f to cardColor.copy(alpha = 0.35f), 1f to Color.Transparent))
    val inset = 1.dp.toPx()
    val zone = Path().apply {
        moveTo(CUT_TOP_X * size.width, inset)
        lineTo(size.width - inset, inset)
        lineTo(size.width - inset, size.height - inset)
        lineTo(CUT_BOTTOM_X * size.width, size.height - inset)
        close()
    }
    drawPath(zone, outline, style = Stroke(width = inset * 2))
}
