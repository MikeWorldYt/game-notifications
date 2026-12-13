// Game art behind a task card, cut along a "/" diagonal and feathered so no visible edge remains.
package com.gamenotif.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlin.math.hypot

// The cut runs from CUT_TOP_X at the top edge to CUT_BOTTOM_X at the bottom edge, as fractions of the card width.
private const val CUT_TOP_X = 0.62f
private const val CUT_BOTTOM_X = 0.40f
private const val FADE_WIDTH = 0.14f

@Composable
fun BoxScope.TaskBannerBackdrop(game: String, imagePath: String?, cardColor: Color) {
    val image = bannerFor(game)
    val custom = rememberFileImage(imagePath)
    // matchParentSize: a plain fillMaxHeight would wrap the image's intrinsic height inside a wrapping parent.
    Box(Modifier.matchParentSize()) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    // The unit normal of the cut points right-down; alpha is 0 on and left of the cut, so every
                    // pixel of the layer's left edge is transparent.
                    val w = size.width
                    val h = size.height
                    val dx = (CUT_TOP_X - CUT_BOTTOM_X) * w
                    val len = hypot(h, dx)
                    val nx = h / len
                    val ny = dx / len
                    val cut = (nx * CUT_TOP_X * w)
                    val end = cut + FADE_WIDTH * w
                    drawRect(
                        Brush.linearGradient(
                            0f to Color.Transparent,
                            0.5f to Color.Black.copy(alpha = 0.55f),
                            1f to Color.Black,
                            start = Offset(nx * cut, ny * cut),
                            end = Offset(nx * end, ny * end),
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                },
        ) {
            if (custom != null) {
                Image(
                    bitmap = custom,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterEnd,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (image != null) {
                Image(
                    painter = painterResource(image),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterEnd,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                AccentBackdrop(game)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent))),
            )
        }
        // Outside the fade mask so the whole bottom row stays readable; card-colored for both themes.
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .background(Brush.verticalGradient(listOf(Color.Transparent, cardColor.copy(alpha = 0.9f)))),
        )
    }
}
