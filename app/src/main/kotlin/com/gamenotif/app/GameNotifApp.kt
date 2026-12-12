// Builds the app container once, before any activity or receiver runs.
package com.gamenotif.app

import android.app.Application

class GameNotifApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.startSyncIfConfigured()
    }
}
