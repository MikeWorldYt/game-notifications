// Turns whatever the user pasted into a minimal Cookie header, keeping only the HoYoLAB login keys.
package com.gamenotif.app.hoyolab

object HoyolabCookies {
    private val KEYS = setOf("ltuid_v2", "ltoken_v2", "ltmid_v2", "ltuid", "ltoken")

    // Accepts a full browser cookie string or one key=value per line; null when no usable login pair is present.
    fun normalize(raw: String): String? {
        val pairs = parse(raw)
        val hasV2 = pairs["ltuid_v2"] != null && pairs["ltoken_v2"] != null
        val hasV1 = pairs["ltuid"] != null && pairs["ltoken"] != null
        if (!hasV2 && !hasV1) return null
        if (accountId(pairs) == null) return null
        return pairs.entries.joinToString("; ") { "${it.key}=${it.value}" }
    }

    fun accountId(cookies: String): String? = accountId(parse(cookies))

    private fun accountId(pairs: Map<String, String>): String? =
        (pairs["ltuid_v2"] ?: pairs["ltuid"])?.takeIf { id -> id.all { it.isDigit() } }

    private fun parse(raw: String): Map<String, String> = raw.split(';', '\n', '\r')
        .mapNotNull { part ->
            val eq = part.indexOf('=')
            if (eq <= 0) return@mapNotNull null
            val key = part.substring(0, eq).trim()
            val value = part.substring(eq + 1).trim().trim('"')
            if (key in KEYS && value.isNotEmpty() && value.none { it.isWhitespace() || it == ',' }) key to value else null
        }
        .toMap()
}
