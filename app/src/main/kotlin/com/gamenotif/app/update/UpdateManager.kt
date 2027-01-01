// Orchestrates check, download and install; lives for the whole process so a download survives screen changes.
package com.gamenotif.app.update

import android.content.Context
import android.content.pm.PackageInstaller
import android.util.Log
import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed interface UpdateState {
    data object Idle : UpdateState
    data class Available(val release: ReleaseInfo) : UpdateState
    data class Downloading(val release: ReleaseInfo, val progress: Float) : UpdateState
    data class Installing(val release: ReleaseInfo) : UpdateState
    data class Failed(val release: ReleaseInfo, val message: UiText) : UpdateState
}

class UpdateManager(
    private val context: Context,
    val config: UpdateConfig,
    private val checker: UpdateChecker,
    private val downloader: ApkDownloader,
    private val installer: ApkInstaller,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val signatureCheck = ApkSignatureCheck(context)
    private val apk = File(context.cacheDir, "update.apk")
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state
    private val _status = MutableStateFlow<UiText?>(null)
    val status: StateFlow<UiText?> = _status
    private val _checking = MutableStateFlow(false)
    val checking: StateFlow<Boolean> = _checking

    fun checkIfDue(nowMillis: Long) {
        if (!config.enabled || nowMillis - config.lastCheckAt < CHECK_INTERVAL_MS) return
        check(nowMillis, manual = false)
    }

    fun checkNow(nowMillis: Long) = check(nowMillis, manual = true)

    fun later() {
        val current = _state.value
        if (current !is UpdateState.Available && current !is UpdateState.Failed) return
        val release = currentRelease() ?: return
        config.dismissedVersion = release.version
        _state.value = UpdateState.Idle
    }

    fun update() {
        val release = when (val current = _state.value) {
            is UpdateState.Available -> current.release
            is UpdateState.Failed -> current.release
            else -> return
        }
        if (!installer.canInstall) {
            installer.openInstallPermissionSettings()
            _state.value = UpdateState.Failed(release, UiText(R.string.update_allow_installs))
            return
        }
        scope.launch { download(release) }
    }

    fun onInstallResult(status: Int, message: String) {
        apk.delete()
        val release = currentRelease() ?: return
        _state.value = when (status) {
            PackageInstaller.STATUS_SUCCESS -> UpdateState.Idle
            else -> UpdateState.Failed(release, installError(status, message))
        }
    }

    private fun check(nowMillis: Long, manual: Boolean) {
        config.lastCheckAt = nowMillis
        scope.launch {
            if (manual) _status.value = UiText(R.string.update_checking)
            _checking.value = true
            try {
                val release = checker.latest()
                val newer = release != null && Versions.isNewer(release.version, installedVersion())
                if (manual) {
                    _status.value = if (newer) {
                        UiText(R.string.update_version_available, listOf(release?.version.orEmpty()))
                    } else {
                        UiText(R.string.update_up_to_date)
                    }
                }
                if (manual) config.dismissedVersion = ""
                if (newer && release != null && release.version != config.dismissedVersion) {
                    _state.compareAndSet(UpdateState.Idle, UpdateState.Available(release))
                }
            } catch (e: Exception) {
                Log.w(TAG, "Update check failed", e)
                if (manual) _status.value = UiText(R.string.update_check_failed)
            } finally {
                _checking.value = false
            }
        }
    }

    private fun download(release: ReleaseInfo) {
        _state.value = UpdateState.Downloading(release, 0f)
        try {
            downloader.download(release.apkUrl, apk, release.sha256) { _state.value = UpdateState.Downloading(release, it) }
            if (!signatureCheck.matchesInstalled(apk)) {
                apk.delete()
                _state.value = UpdateState.Failed(release, SIGNATURE_MISMATCH)
                return
            }
            _state.value = UpdateState.Installing(release)
            installer.install(apk)
        } catch (e: Exception) {
            Log.w(TAG, "Update failed", e)
            apk.delete()
            val reason = if (e is UpdateException) e.text else UiText(R.string.update_download_failed)
            _state.value = UpdateState.Failed(release, reason)
        }
    }

    private fun currentRelease(): ReleaseInfo? = when (val current = _state.value) {
        is UpdateState.Available -> current.release
        is UpdateState.Downloading -> current.release
        is UpdateState.Installing -> current.release
        is UpdateState.Failed -> current.release
        UpdateState.Idle -> null
    }

    private fun installError(status: Int, message: String): UiText = when {
        status == PackageInstaller.STATUS_FAILURE_ABORTED -> UiText(R.string.update_cancelled)
        message.contains("UPDATE_INCOMPATIBLE") || status == PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
            SIGNATURE_MISMATCH
        else -> UiText(R.string.update_install_failed, listOf(message))
    }

    fun installedVersion(): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

    private companion object {
        const val TAG = "UpdateManager"
        const val CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L
        val SIGNATURE_MISMATCH = UiText(R.string.update_signature)
    }
}
