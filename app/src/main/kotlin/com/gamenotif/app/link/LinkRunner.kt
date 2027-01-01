// One read per link at a time; any failure becomes the stored status, so silent refreshes never throw.
package com.gamenotif.app.link

import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONException
import java.io.IOException

// Messages must carry no credential or account data, since they are shown and stored as the last status.
open class LinkException(val kind: String, val status: LinkStatus) : Exception(kind)

class LinkRunner(
    private val config: LinkConfig,
    private val tag: String,
    private val missingSecret: LinkMessage,
    private val networkMessage: LinkMessage,
    private val unexpectedMessage: LinkMessage,
) {
    private val running = Mutex()

    suspend fun guard(block: suspend () -> LinkStatus): LinkStatus = running.withLock {
        if (!config.hasSecret) return@withLock LinkStatus(missingSecret).also { config.lastStatus = it }
        val status = try {
            block().also { config.lastSyncAt = System.currentTimeMillis() }
        } catch (e: LinkException) {
            failure(e.kind, e, e.status)
        } catch (e: IOException) {
            failure("NETWORK", e, LinkStatus(networkMessage))
        } catch (e: JSONException) {
            failure("UNEXPECTED", e, LinkStatus(unexpectedMessage))
        }
        config.lastStatus = status
        status
    }

    // Only the error kind and class are logged; exception text could carry request details.
    private fun failure(kind: String, e: Exception, status: LinkStatus): LinkStatus {
        Log.w(tag, "Read failed: $kind (${e::class.java.simpleName})")
        return status
    }
}
