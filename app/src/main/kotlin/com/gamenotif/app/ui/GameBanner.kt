// Game header art shared by the task list and the game picker: banner image, or an accent card with the initial.
package com.gamenotif.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// The scrim only darkens the lower part so the artwork stays vivid behind the title.
private const val SCRIM_START = 0.45f

@Composable
fun GameBanner(game: String, modifier: Modifier = Modifier) {
    GameArt(game, modifier.fillMaxWidth().height(112.dp))
}

@Composable
fun GameArt(game: String, modifier: Modifier = Modifier, titleStyle: TextStyle = MaterialTheme.typography.titleLarge) {
    val image = bannerFor(game)
    Box(modifier = modifier.clip(MaterialTheme.shapes.medium)) {
        if (image != null) {
            Image(
                painter = painterResource(image),
                contentDescription = game,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AccentBackdrop(game)
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        SCRIM_START to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.6f),
                    ),
                ),
        )
        Text(
            game,
            style = titleStyle,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        )
    }
}

@Composable
fun AccentBackdrop(game: String) {
    val accent = accentFor(game)
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(accent, lerp(accent, Color.Black, 0.45f)))),
    ) {
        Text(
            game.trim().firstOrNull()?.uppercase() ?: "?",
            fontSize = 88.sp,
            fontWeight = FontWeight.Black,
            color = Color.White.copy(alpha = 0.22f),
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 16.dp),
        )
    }
}
