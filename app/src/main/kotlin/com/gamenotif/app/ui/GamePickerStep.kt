// Create step 1: pick a catalog game, or "Other game" to type any name.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.CatalogGame
import com.gamenotif.app.data.catalog.GameCatalog

private val CARD_HEIGHT = 120.dp

@Composable
fun GamePickerStep(onPick: (CatalogGame?) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(GameCatalog.games, key = { it.id }) { game ->
            Card(onClick = { onPick(game) }) {
                GameArt(
                    game.name,
                    Modifier.fillMaxWidth().height(CARD_HEIGHT),
                    titleStyle = MaterialTheme.typography.titleMedium,
                )
            }
        }
        item(key = "other") { OtherGameCard { onPick(null) } }
    }
}

@Composable
private fun OtherGameCard(onClick: () -> Unit) {
    OutlinedCard(onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().height(CARD_HEIGHT),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.create_other_game), style = MaterialTheme.typography.titleMedium)
        }
    }
}
