// Fetches a pasted audio link over HTTPS only, sending nothing that identifies the user.
package com.gamenotif.app.data

import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.URL
import java.util.concurrent.TimeUnit

private const val MAX_SOUND_MB = 5
const val MAX_SOUND_BYTES = MAX_SOUND_MB * 1024L * 1024L

class SoundImportException(val text: UiText, cause: Throwable? = null) : Exception(text.toString(), cause)

private fun tooLarge() = SoundImportException(UiText(R.string.sound_error_size, listOf(MAX_SOUND_MB)))

// A null progress means the total size is unknown.
suspend fun InputStream.copySound(
    target: File,
    total: Long,
    onProgress: (Float?) -> Unit,
    deadlineNanos: Long? = null,
) {
    if (total > MAX_SOUND_BYTES) throw tooLarge()
    target.outputStream().use { output ->
        val buffer = ByteArray(16 * 1024)
        var copied = 0L
        while (true) {
            currentCoroutineContext().ensureActive()
            // The read timeout alone never stops a server that trickles bytes.
            if (deadlineNanos != null && System.nanoTime() > deadlineNanos) {
                throw SoundImportException(UiText(R.string.sound_error_timeout))
            }
            val count = read(buffer)
            if (count < 0) break
            copied += count
            if (copied > MAX_SOUND_BYTES) throw tooLarge()
            output.write(buffer, 0, count)
            onProgress(if (total > 0) copied.toFloat() / total else null)
        }
    }
}

class SoundDownloader {
    // Returns the final URL, whose path names the file.
    suspend fun download(link: String, target: File, onProgress: (Float?) -> Unit): URL {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TOTAL_TIMEOUT_S)
        var url = httpsUrl(null, link.trim())
        repeat(MAX_REDIRECTS + 1) {
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                // The platform default names the device model.
                connection.setRequestProperty("User-Agent", "GameNotif")
                val code = connection.responseCode
                if (code == HttpURLConnection.HTTP_OK) {
                    connection.inputStream.use { it.copySound(target, connection.contentLengthLong, onProgress, deadline) }
                    return url
                }
                val location = connection.getHeaderField("Location")
                if (code !in REDIRECT_CODES || location == null) {
                    throw SoundImportException(UiText(R.string.sound_error_http, listOf(code)))
                }
                url = httpsUrl(url, location)
            } finally {
                connection.disconnect()
            }
        }
        throw SoundImportException(UiText(R.string.sound_error_redirects))
    }

    private fun httpsUrl(base: URL?, link: String): URL {
        val url = try {
            URL(base, link)
        } catch (e: MalformedURLException) {
            throw SoundImportException(UiText(R.string.sound_error_https), e)
        }
        if (url.protocol != "https" || url.host.isEmpty()) throw SoundImportException(UiText(R.string.sound_error_https))
        return url
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
        const val TOTAL_TIMEOUT_S = 60L
        const val MAX_REDIRECTS = 5
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
    }
}
