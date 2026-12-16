// Where each account link signs in on its official site and which session cookie the app keeps from it afterwards.
package com.gamenotif.app.link

import android.webkit.CookieManager
import android.webkit.WebStorage
import com.gamenotif.app.hoyolab.HoyolabCookies
import com.gamenotif.app.skport.SkportToken

class WebLogin(
    val loginUrl: String,
    private val cookieUrls: List<String>,
    private val extract: (Map<String, String>) -> String?,
    // Login cookies can arrive over several responses; an incomplete credential is taken only once it stops changing.
    val isComplete: (String) -> Boolean,
) {
    fun readCredential(): String? {
        val manager = CookieManager.getInstance()
        val cookies = cookieUrls.flatMap { parse(manager.getCookie(it).orEmpty()).toList() }.toMap()
        return extract(cookies)
    }

    private fun parse(header: String): Map<String, String> = header.split(';').mapNotNull { part ->
        val eq = part.indexOf('=')
        if (eq <= 0) null else part.substring(0, eq).trim() to part.substring(eq + 1).trim()
    }.toMap()

    companion object {
        // The login WebView shares the app-wide cookie jar and storage; wiping both leaves no web session behind.
        fun clearWebSession(onCleared: () -> Unit = {}) {
            WebStorage.getInstance().deleteAllData()
            val manager = CookieManager.getInstance()
            manager.removeAllCookies {
                manager.flush()
                onCleared()
            }
        }
    }
}

val HOYOLAB_LOGIN = WebLogin(
    loginUrl = "https://www.hoyolab.com/home",
    cookieUrls = listOf("https://www.hoyolab.com", "https://bbs-api-os.hoyolab.com"),
    extract = { cookies -> HoyolabCookies.normalize(cookies.entries.joinToString("\n") { "${it.key}=${it.value}" }) },
    isComplete = { it.contains("ltmid_v2=") },
)

val SKPORT_LOGIN = WebLogin(
    loginUrl = "https://game.skport.com/endfield/sign-in",
    cookieUrls = listOf("https://game.skport.com", "https://www.skport.com", "https://web-api.skport.com"),
    extract = { cookies -> cookies["ACCOUNT_TOKEN"]?.let { SkportToken.normalize(it) } },
    isComplete = { true },
)
