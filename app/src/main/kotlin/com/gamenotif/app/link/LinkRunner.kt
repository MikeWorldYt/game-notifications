// One read per link at a time; any failure becomes the stored status, so silent refreshes never throw.
package com.gamenotif.app.link

import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONException
import java.io.IOException

// Messages must carry no credential or account data, since they are shown and stored as the last status.
open class LinkException(val kind: String, message: String) : Exception(message)

class LinkRunner(
    private val config: LinkConfig,
    private val tag: String,
    private val missingSecret: String,
    private val networkMessage: String,
    private val unexpectedMessage: String,
) {
    private val running = Mutex()

    suspend fun guard(block: suspend () -> String): String = running.withLock {
        if (!config.hasSecret) return@withLock missingSecret.also { config.lastStatus = it }
        val status = try {
            block().also { config.lastSyncAt = System.currentTimeMillis() }
        } catch (e: LinkException) {
            failure(e.kind, e, e.message.orEmpty())
        } catch (e: IOException) {
            failure("NETWORK", e, networkMessage)
        } catch (e: JSONException) {
            failure("UNEXPECTED", e, unexpectedMessage)
        }
        config.lastStatus = status
        status
    }

    // Only the error kind and class are logged; exception text could carry request details.
    private fun failure(kind: String, e: Exception, message: String): String {
        Log.w(tag, "Read failed: $kind (${e::class.java.simpleName})")
        return message
    }
}
