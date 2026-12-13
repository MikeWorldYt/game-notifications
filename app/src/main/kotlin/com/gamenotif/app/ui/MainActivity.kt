// Single activity; hosts the Compose UI and owns the view models.
package com.gamenotif.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.ui.theme.GameNotifTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TasksViewModel by viewModels { TasksViewModel.Factory }
    private val syncViewModel: SyncSettingsViewModel by viewModels { SyncSettingsViewModel.Factory }
    private val hoyolabViewModel: HoyolabViewModel by viewModels { HoyolabViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameNotifTheme {
                GameNotifScreen(viewModel, syncViewModel, hoyolabViewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (application as GameNotifApp).container.hoyolabAutoRefresh.start()
    }

    override fun onStop() {
        (application as GameNotifApp).container.hoyolabAutoRefresh.stop()
        super.onStop()
    }
}
