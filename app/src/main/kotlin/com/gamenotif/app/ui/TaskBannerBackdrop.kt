// Game art behind a task card, cut along a "/" diagonal and feathered so no visible edge remains.
package com.gamenotif.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.gamenotif.app.data.BANNER_ASPECT

@Composable
fun BoxScope.TaskBannerBackdrop(game: String, imagePath: String?) {
    val image = bannerFor(game)
    val custom = rememberFileImage(imagePath)
    // matchParentSize: a plain fillMaxHeight would wrap the image's intrinsic height inside a wrapping parent.
    Box(Modifier.matchParentSize()) {
        // As tall as the card and right-aligned, so the cut crosses the picture exactly where the framer shows it.
        Box(
            Modifier
                .fillMaxSize()
                .wrapContentWidth(Alignment.End, unbounded = true)
                .aspectRatio(BANNER_ASPECT, matchHeightConstraintsFirst = true)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawCutFade()
                },
        ) {
            if (custom != null) {
                Image(
                    bitmap = custom,
                    contentDescription = null,
                    // A picture framed short of the left side is narrower than the box.
                    contentScale = ContentScale.FillHeight,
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
        }
    }
}
