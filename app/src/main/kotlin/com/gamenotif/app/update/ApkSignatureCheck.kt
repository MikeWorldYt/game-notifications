// Detects a signing-key mismatch before install, so users get a clear message instead of a package conflict.
package com.gamenotif.app.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import java.io.File
import java.security.MessageDigest

class ApkSignatureCheck(private val context: Context) {
    fun matchesInstalled(apk: File): Boolean {
        val pm = context.packageManager
        val archive = archiveInfo(pm, apk) ?: throw UpdateException(UiText(R.string.update_unreadable))
        val installed = pm.getPackageInfo(context.packageName, flags())
        val installedCerts = current(installed)
        val archiveCerts = history(archive)
        return installedCerts.isNotEmpty() && archiveCerts.any { it in installedCerts }
    }

    @Suppress("DEPRECATION")
    private fun flags(): Int =
        if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES

    @Suppress("DEPRECATION")
    private fun archiveInfo(pm: PackageManager, apk: File): PackageInfo? =
        pm.getPackageArchiveInfo(apk.absolutePath, flags())

    @Suppress("DEPRECATION")
    private fun current(info: PackageInfo): Set<String> =
        if (Build.VERSION.SDK_INT >= 28) hashes(info.signingInfo?.apkContentsSigners) else hashes(info.signatures)

    // A rotated key lists its older certs in the history, so an old-key install still matches.
    @Suppress("DEPRECATION")
    private fun history(info: PackageInfo): Set<String> {
        if (Build.VERSION.SDK_INT < 28) return hashes(info.signatures)
        val signing = info.signingInfo ?: return emptySet()
        return if (signing.hasMultipleSigners()) hashes(signing.apkContentsSigners) else hashes(signing.signingCertificateHistory)
    }

    private fun hashes(signatures: Array<Signature>?): Set<String> {
        val digest = MessageDigest.getInstance("SHA-256")
        return signatures.orEmpty().map { digest.digest(it.toByteArray()).joinToString("") { b -> "%02x".format(b) } }.toSet()
    }
}
