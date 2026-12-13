// Trades the stored ACCOUNT_TOKEN for a short-lived cred and signing salt, kept in memory only and renewed every 30 min.
package com.gamenotif.app.skport

import org.json.JSONObject

internal class SkportSession(private val token: () -> String) {
    private class Credentials(val token: String, val cred: String, val salt: String, val obtainedAt: Long)

    @Volatile private var credentials: Credentials? = null

    // A rejected session is rebuilt from the account token once; a second rejection means the token itself is dead.
    fun signedGet(path: String, query: String, extraHeaders: Map<String, String> = emptyMap()): JSONObject {
        try {
            return call(path, query, extraHeaders, valid())
        } catch (e: SkportException) {
            if (e.error != SkportError.SESSION_EXPIRED) throw e
        }
        credentials = null
        return call(path, query, extraHeaders, valid())
    }

    private fun call(path: String, query: String, extra: Map<String, String>, creds: Credentials): JSONObject {
        val url = ZONAI_HOST + path + if (query.isEmpty()) "" else "?$query"
        val headers = SkportSigner.headers(path, query, creds.salt) + extra + ("cred" to creds.cred)
        return zonaiData(SkportHttp.get(url, headers))
    }

    private fun valid(): Credentials {
        val accountToken = token()
        val now = System.currentTimeMillis()
        val cached = credentials?.takeIf { it.token == accountToken }
        if (cached != null && now - cached.obtainedAt < TTL_MS) return cached
        val renewed = cached?.let { old ->
            try {
                Credentials(accountToken, old.cred, refreshSalt(old.cred), now)
            } catch (e: SkportException) {
                if (e.error != SkportError.SESSION_EXPIRED) throw e
                null
            }
        }
        return (renewed ?: login(accountToken, now)).also { credentials = it }
    }

    private fun login(accountToken: String, now: Long): Credentials {
        val code = grantCode(accountToken)
        val data = zonaiData(
            SkportHttp.post("$ZONAI_HOST/web/v1/user/auth/generate_cred_by_code", JSONObject().put("kind", 1).put("code", code)),
        )
        val cred = data.optString("cred").ifEmpty { throw SkportException(SkportError.UNEXPECTED, "no cred") }
        val salt = data.optString("token").ifEmpty { refreshSalt(cred) }
        return Credentials(accountToken, cred, salt, now)
    }

    // Any refusal at the account host means the pasted token is wrong or expired.
    private fun grantCode(accountToken: String): String {
        val body = JSONObject().put("token", accountToken).put("appCode", APP_CODE).put("type", 0)
        val response = try {
            SkportHttp.post("$ACCOUNT_HOST/user/oauth2/v2/grant", body)
        } catch (e: SkportException) {
            throw if (e.error == SkportError.SESSION_EXPIRED) SkportException(SkportError.TOKEN_INVALID) else e
        }
        if (response.optInt("status", Int.MIN_VALUE) != 0) throw SkportException(SkportError.TOKEN_INVALID)
        val code = response.optJSONObject("data")?.optString("code").orEmpty()
        return code.ifEmpty { throw SkportException(SkportError.UNEXPECTED, "no grant code") }
    }

    private fun refreshSalt(cred: String): String {
        val data = zonaiData(SkportHttp.get("$ZONAI_HOST/web/v1/auth/refresh", mapOf("cred" to cred)))
        return data.optString("token").ifEmpty { throw SkportException(SkportError.UNEXPECTED, "no salt") }
    }

    // Only 10001 is documented (akef) as a dead session; other codes are shown as-is, they carry no account data.
    private fun zonaiData(response: JSONObject): JSONObject {
        when (val code = response.optInt("code", Int.MIN_VALUE)) {
            0 -> Unit
            SESSION_GONE -> throw SkportException(SkportError.SESSION_EXPIRED)
            else -> throw SkportException(SkportError.UNEXPECTED, "code $code")
        }
        return response.optJSONObject("data") ?: throw SkportException(SkportError.UNEXPECTED, "no data")
    }

    private companion object {
        const val ACCOUNT_HOST = "https://as.gryphline.com"
        const val ZONAI_HOST = "https://zonai.skport.com"
        const val APP_CODE = "6eb76d4e13aa36e6"
        const val SESSION_GONE = 10001
        const val TTL_MS = 30 * 60_000L
    }
}
