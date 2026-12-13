// Single place mapping game names to their banner artwork and accent color.
package com.gamenotif.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.GameCatalog

// Keys are lowercase game names as stored on tasks; games without an entry get an accent-color header.
private val banners = mapOf(
    "blue archive" to R.drawable.banner_blue_archive,
    "wplace" to R.drawable.banner_wplace,
    "genshin impact" to R.drawable.banner_genshin_impact,
    "uma musume" to R.drawable.banner_uma_musume,
    "arknights: endfield" to R.drawable.banner_arknights_endfield,
    "zenless zone zero" to R.drawable.banner_zenless_zone_zero,
    "limbus company" to R.drawable.banner_limbus_company,
    "mudae" to R.drawable.banner_mudae,
)

// Saturated enough to keep white titles readable in both themes.
private val fallbackAccents = listOf(0xFF5E35B1, 0xFF00897B, 0xFFEF6C00, 0xFF3949AB, 0xFFC2185B, 0xFF6D4C41)

@DrawableRes
fun bannerFor(game: String): Int? = banners[game.trim().lowercase()]

fun accentFor(game: String): Color {
    val accent = GameCatalog.byName(game)?.accent
        ?: fallbackAccents[Math.floorMod(game.trim().lowercase().hashCode(), fallbackAccents.size)]
    return Color(accent)
}
