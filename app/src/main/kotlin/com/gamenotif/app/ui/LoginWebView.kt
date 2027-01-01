// Full-screen sign-in on the official site; afterwards only the session cookie is read, never page content or inputs.
package com.gamenotif.app.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.gamenotif.app.R
import com.gamenotif.app.link.WebLogin
import kotlinx.coroutines.delay

private const val POLL_MS = 1_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginWebView(login: WebLogin, hint: String, onCredential: (String) -> Unit, onCancel: () -> Unit) {
    var host by remember { mutableStateOf("") }
    var webView by remember { mutableStateOf<WebView?>(null) }
    // Wiped before loading too, so a session left by a killed process is never reused.
    var cleared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { WebLogin.clearWebSession { cleared = true } }
    DisposableEffect(Unit) {
        onDispose {
            webView?.apply {
                stopLoading()
                clearCache(true)
                clearFormData()
                clearHistory()
                destroy()
            }
            WebLogin.clearWebSession()
        }
    }
    LaunchedEffect(cleared) {
        if (!cleared) return@LaunchedEffect
        var previous: String? = null
        while (true) {
            delay(POLL_MS)
            val credential = login.readCredential()
            if (credential != null && (login.isComplete(credential) || credential == previous)) {
                onCredential(credential)
                return@LaunchedEffect
            }
            previous = credential
        }
    }
    BackHandler {
        val view = webView
        if (view != null && view.canGoBack()) view.goBack() else onCancel()
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            navigationIcon = {
                IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_cancel)) }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.link_secure_connection), Modifier.size(16.dp))
                    Text(host, Modifier.padding(start = 6.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
        )
        Text(hint, Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall)
        if (cleared) {
            AndroidView(
                factory = { context -> loginView(context, login.loginUrl) { host = it }.also { webView = it } },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

// JavaScript is needed by the login pages themselves; the app never injects any script or bridge.
@SuppressLint("SetJavaScriptEnabled")
private fun loginView(context: Context, url: String, onHost: (String) -> Unit): WebView =
    WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.setGeolocationEnabled(false)
        settings.setSupportMultipleWindows(false)
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        CookieManager.getInstance().setAcceptCookie(true)
        // The sign-in form may be served from the account domain while the session cookie lands on the site domain.
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
        webViewClient = HttpsOnlyClient(onHost)
        loadUrl(url)
    }

private class HttpsOnlyClient(private val onHost: (String) -> Unit) : WebViewClient() {
    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
        request.url.scheme != "https"

    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) = onHost(hostOf(url))

    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) = onHost(hostOf(url))

    private fun hostOf(url: String?): String = url?.let { Uri.parse(it).host }.orEmpty()
}
