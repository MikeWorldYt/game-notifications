// Framer overlay outlining the zone of the picture the card shows untouched.
package com.gamenotif.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

internal fun DrawScope.drawZoneOutline(color: Color) {
    val inset = 1.dp.toPx()
    val zone = Path().apply {
        moveTo(CUT_TOP_X * size.width, inset)
        lineTo(size.width - inset, inset)
        lineTo(size.width - inset, size.height - inset)
        lineTo(CUT_BOTTOM_X * size.width, size.height - inset)
        close()
    }
    drawPath(zone, color, style = Stroke(width = inset * 2))
}
