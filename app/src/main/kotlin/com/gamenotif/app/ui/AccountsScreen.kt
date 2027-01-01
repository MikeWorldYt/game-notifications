// Lists the connectable accounts so Settings needs a single row however many accounts exist.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R

const val HOYOLAB = "hoyolab"
const val SKPORT = "skport"

data class AccountEntry(val id: String, val name: String, val games: String, val connected: Boolean)

// Adding an account means one more entry here plus its LinkViewModel.
val ACCOUNTS = listOf(
    AccountEntry(HOYOLAB, "HoYoLAB", "Genshin Impact, Zenless Zone Zero", false),
    AccountEntry(SKPORT, "SKPORT", "Arknights: Endfield", false),
)

@Composable
fun accountsSummary(accounts: List<AccountEntry>): String = accounts
    .map { stringResource(if (it.connected) R.string.account_summary_connected else R.string.account_summary_not_connected, it.name) }
    .joinToString(" \u00B7 ")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    accounts: List<AccountEntry>,
    onOpen: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text(stringResource(R.string.accounts_title)) },
            navigationIcon = {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
            },
        )
        accounts.forEach { account ->
            ListItem(
                modifier = Modifier.clickable { onOpen(account.id) },
                headlineContent = { Text(account.name) },
                supportingContent = { Text(account.games) },
                trailingContent = {
                    Text(
                        stringResource(if (account.connected) R.string.account_connected else R.string.account_not_connected),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (account.connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            HorizontalDivider()
        }
    }
}
