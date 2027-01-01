// Keeps card text and buttons readable over art without dimming the picture itself.
package com.gamenotif.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

private val HALO_RADIUS = 4.dp

// A card-colored glow around every glyph of the card's text styles.
@Composable
fun TextHalo(color: Color, content: @Composable () -> Unit) {
    val shadow = Shadow(color, Offset.Zero, with(LocalDensity.current) { HALO_RADIUS.toPx() })
    val type = MaterialTheme.typography
    MaterialTheme(
        typography = type.copy(
            headlineMedium = type.headlineMedium.copy(shadow = shadow),
            headlineSmall = type.headlineSmall.copy(shadow = shadow),
            titleMedium = type.titleMedium.copy(shadow = shadow),
            bodyMedium = type.bodyMedium.copy(shadow = shadow),
            labelLarge = type.labelLarge.copy(shadow = shadow),
            labelMedium = type.labelMedium.copy(shadow = shadow),
        ),
        content = content,
    )
}

@Composable
fun OverlayIcon(icon: ImageVector, description: String, tint: Color) {
    Icon(icon, description, Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape).padding(4.dp), tint)
}
