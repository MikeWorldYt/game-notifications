// Reads a linked account while the app is in the foreground: on open and whenever a network comes back; no polling while closed.
package com.gamenotif.app.link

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

class LinkAutoRefresh(
    context: Context,
    private val name: String,
    private val isReady: () -> Boolean,
    private val refresh: suspend () -> Unit,
) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    // An unexpected failure in a silent refresh is logged; it must never crash the app.
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, e -> Log.e(TAG, "$name auto refresh failed", e) },
    )
    private val lastAttemptAt = AtomicLong(0L)
    private var callback: ConnectivityManager.NetworkCallback? = null

    // Registering fires onAvailable at once when already online, which covers the refresh on app open.
    fun start() {
        if (callback != null) return
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refreshThrottled()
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

    private fun refreshThrottled() {
        if (!isReady()) return
        val now = System.currentTimeMillis()
        val last = lastAttemptAt.get()
        if (now - last < THROTTLE_MS || !lastAttemptAt.compareAndSet(last, now)) return
        scope.launch { refresh() }
    }

    private companion object {
        const val TAG = "LinkAutoRefresh"
        const val THROTTLE_MS = 5 * 60_000L
    }
}
