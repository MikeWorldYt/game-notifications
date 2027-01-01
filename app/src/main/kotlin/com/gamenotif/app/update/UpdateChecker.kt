// Asks the public GitHub releases API for the latest release; sends no token and no user data.
package com.gamenotif.app.update

import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class UpdateChecker {
    // Returns null when the latest release has no APK asset.
    fun latest(): ReleaseInfo? {
        val connection = URL(LATEST_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "GameNotif-Updater")
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) throw UpdateException(UiText(R.string.update_rate_limit))
            if (code !in 200..299) throw UpdateException(UiText(R.string.update_github_http, listOf(code)))
            return parse(JSONObject(connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }))
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(json: JSONObject): ReleaseInfo? {
        val assets = json.optJSONArray("assets") ?: return null
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            if (!asset.optString("name").endsWith(".apk", ignoreCase = true)) continue
            val digest = asset.optString("digest")
            return ReleaseInfo(
                version = Versions.clean(json.getString("tag_name")),
                apkUrl = asset.getString("browser_download_url"),
                sha256 = digest.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase(),
            )
        }
        return null
    }

    private companion object {
        const val LATEST_URL = "https://api.github.com/repos/MikeWorldYt/game-notifications/releases/latest"
        const val TIMEOUT_MS = 15_000
    }
}
