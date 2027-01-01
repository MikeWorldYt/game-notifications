// Single activity; hosts the Compose UI and owns the view models.
package com.gamenotif.app.ui

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.l10n.localized
import com.gamenotif.app.ui.theme.GameNotifTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TasksViewModel by viewModels { TasksViewModel.Factory }
    private val updateViewModel: UpdateViewModel by viewModels { UpdateViewModel.Factory }
    private val syncViewModel: SyncSettingsViewModel by viewModels { SyncSettingsViewModel.Factory }
    // Both links share one class, so each needs its own key or the provider would hand back the same instance.
    private val hoyolabViewModel by lazy { linkViewModel("hoyolab", LinkViewModel.HoyolabFactory) }
    private val skportViewModel by lazy { linkViewModel("skport", LinkViewModel.SkportFactory) }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.localized())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Restored state may hold an unsaved form that still points at an unused sound.
        if (savedInstanceState == null) viewModel.pruneSounds()
        setContent {
            GameNotifTheme {
                GameNotifScreen(viewModel, syncViewModel, hoyolabViewModel, skportViewModel, updateViewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (application as GameNotifApp).container.linkAutoRefreshes.forEach { it.start() }
        updateViewModel.checkIfDue()
    }

    override fun onStop() {
        (application as GameNotifApp).container.linkAutoRefreshes.forEach { it.stop() }
        super.onStop()
    }

    private fun linkViewModel(key: String, factory: ViewModelProvider.Factory): LinkViewModel =
        ViewModelProvider(this, factory)[key, LinkViewModel::class.java]
}
