// The one definition of the card's diagonal: art is untouched on and right of it and fades out only left of it.
package com.gamenotif.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.hypot

// The cut runs from CUT_TOP_X at the top to CUT_BOTTOM_X at the bottom, as fractions of the banner box width.
const val CUT_TOP_X = 0.62f
const val CUT_BOTTOM_X = 0.40f
private const val FADE_OF_HEIGHT = 0.35f

// Leftmost x the fade reaches, on the bottom edge; art left of it never shows.
internal fun fadeStart(box: Size) =
    CUT_BOTTOM_X * box.width - FADE_OF_HEIGHT * hypot(box.height, (CUT_TOP_X - CUT_BOTTOM_X) * box.width)

// Masks the current offscreen layer, whose size must be the banner box.
internal fun DrawScope.drawCutFade() {
    val dx = (CUT_TOP_X - CUT_BOTTOM_X) * size.width
    val length = hypot(size.height, dx)
    // Perpendicular to the cut, so the fade's iso-lines run parallel to it.
    val normal = Offset(size.height / length, dx / length)
    val onCut = normal * (normal.x * CUT_TOP_X * size.width)
    drawRect(
        Brush.linearGradient(
            0f to Color.Transparent,
            0.5f to Color.Black.copy(alpha = 0.45f),
            1f to Color.Black,
            start = onCut - normal * (FADE_OF_HEIGHT * size.height),
            end = onCut,
        ),
        blendMode = BlendMode.DstIn,
    )
}
