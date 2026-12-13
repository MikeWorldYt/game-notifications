// Turns whatever the user pasted (bare value, ACCOUNT_TOKEN=... or a URL-encoded cookie) into the raw account token.
package com.gamenotif.app.skport

import java.net.URLDecoder

object SkportToken {
    private const val COOKIE_NAME = "ACCOUNT_TOKEN="

    // Null when nothing usable is left; the token itself is never logged or echoed back.
    fun normalize(raw: String): String? {
        val start = raw.indexOf(COOKIE_NAME).let { if (it < 0) 0 else it + COOKIE_NAME.length }
        val value = raw.substring(start).split(';', '\n', '\r').first().trim().trim('"')
        // Browsers show the cookie URL-encoded (%2F); a literal '+' is kept because the token may be base64.
        val decoded = try {
            URLDecoder.decode(value.replace("+", "%2B"), "UTF-8")
        } catch (e: IllegalArgumentException) {
            return null
        }
        return decoded.takeIf { token -> token.isNotEmpty() && token.none { it.isWhitespace() || it == ';' || it == ',' } }
    }
}
