// Reads HoYoLAB while the app is in the foreground: on open and whenever a network comes back; no polling while closed.
package com.gamenotif.app.hoyolab

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class HoyolabAutoRefresh(
    context: Context,
    private val config: HoyolabConfig,
    private val sync: HoyolabSync,
) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    // An unexpected failure in a silent refresh is logged; it must never crash the app.
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, e -> Log.e(TAG, "Auto refresh failed", e) },
    )
    private val lastAttemptAt = AtomicLong(0L)
    private var callback: ConnectivityManager.NetworkCallback? = null

    // Registering fires onAvailable at once when already online, which covers the refresh on app open.
    fun start() {
        if (callback != null) return
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refresh()
        }
        try {
            connectivity.registerDefaultNetworkCallback(networkCallback)
            callback = networkCallback
        } catch (e: RuntimeException) {
            Log.w(TAG, "Network callback unavailable", e)
        }
    }

    fun stop() {
        val registered = callback ?: return
        callback = null
        try {
            connectivity.unregisterNetworkCallback(registered)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Network callback was not registered", e)
        }
    }

    private fun refresh() {
        if (!config.isReady) return
        val now = System.currentTimeMillis()
        val last = lastAttemptAt.get()
        if (now - last < THROTTLE_MS || !lastAttemptAt.compareAndSet(last, now)) return
        scope.launch { sync.sync() }
    }

    private companion object {
        const val TAG = "HoyolabAutoRefresh"
        const val THROTTLE_MS = 5 * 60_000L
    }
}
