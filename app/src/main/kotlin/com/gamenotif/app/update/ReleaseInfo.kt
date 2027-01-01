// A GitHub release that can be installed, plus the version ordering used to decide if it is newer.
package com.gamenotif.app.update

import com.gamenotif.app.l10n.UiText

data class ReleaseInfo(
    val version: String,
    val apkUrl: String,
    val sha256: String?,
)

class UpdateException(val text: UiText) : Exception(text.toString())

internal object Versions {
    fun isNewer(remote: String, installed: String): Boolean {
        val a = parse(remote)
        val b = parse(installed)
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff > 0
        }
        return false
    }

    fun clean(tag: String): String = tag.trim().removePrefix("v").removePrefix("V")

    // Pre-release suffixes such as "-beta" are ignored on purpose; only the numeric core is compared.
    private fun parse(version: String): List<Int> =
        clean(version).substringBefore('-').substringBefore('+').split('.').map { it.toIntOrNull() ?: 0 }
}
