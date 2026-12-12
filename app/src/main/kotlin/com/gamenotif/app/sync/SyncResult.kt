// Outcome of one sync run, shaped for the caller to report or retry.
package com.gamenotif.app.sync

sealed interface SyncResult {
    data class Success(val pulled: Int, val pushed: Int) : SyncResult
    data object NotConfigured : SyncResult
    data class Failure(val message: String) : SyncResult
}
