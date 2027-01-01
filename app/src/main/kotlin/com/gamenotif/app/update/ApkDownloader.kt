// Streams a release APK to disk over HTTPS, following redirects only inside GitHub's own hosts, and checks its sha256.
package com.gamenotif.app.update

import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class ApkDownloader {
    fun download(url: String, target: File, expectedSha256: String?, onProgress: (Float) -> Unit) {
        val connection = open(url)
        try {
            val total = connection.contentLengthLong
            val digest = MessageDigest.getInstance("SHA-256")
            var read = 0L
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        digest.update(buffer, 0, count)
                        read += count
                        if (total > 0) onProgress(read.toFloat() / total)
                    }
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (expectedSha256 != null && actual != expectedSha256) {
                target.delete()
                throw UpdateException(UiText(R.string.update_checksum))
            }
        } catch (e: Exception) {
            target.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }

    private fun open(startUrl: String): HttpURLConnection {
        var url = startUrl
        repeat(MAX_REDIRECTS + 1) {
            requireTrusted(url)
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = false
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("User-Agent", "GameNotif-Updater")
            val code = connection.responseCode
            if (code in 200..299) return connection
            val location = connection.getHeaderField("Location")
            connection.disconnect()
            if (code !in REDIRECT_CODES || location == null) throw UpdateException(UiText(R.string.update_download_http, listOf(code)))
            url = URL(URL(url), location).toString()
        }
        throw UpdateException(UiText(R.string.update_redirects))
    }

    private fun requireTrusted(url: String) {
        val parsed = URL(url)
        val host = parsed.host.lowercase()
        val trusted = TRUSTED_HOSTS.any { host == it || host.endsWith(".$it") }
        if (parsed.protocol != "https" || !trusted) throw UpdateException(UiText(R.string.update_untrusted))
    }

    private companion object {
        const val BUFFER_SIZE = 16 * 1024
        const val TIMEOUT_MS = 30_000
        const val MAX_REDIRECTS = 5
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        val TRUSTED_HOSTS = listOf("github.com", "githubusercontent.com")
    }
}
