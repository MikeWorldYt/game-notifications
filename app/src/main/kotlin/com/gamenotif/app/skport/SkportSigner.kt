// SKPORT "V2" request signature as reverse-engineered by the community (skport-api-docs, akef); unofficial.
package com.gamenotif.app.skport

import java.security.MessageDigest
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

internal object SkportSigner {
    private const val PLATFORM = "3"
    private const val V_NAME = "1.0.0"

    // sign = MD5(hex(HMAC-SHA256(path + body + timestamp + headerJson, salt))); body is the query string for GET.
    fun headers(path: String, body: String, salt: String, timestamp: String = epochSeconds()): Map<String, String> {
        // The server hashes this exact compact JSON, so key order and spacing matter.
        val headerJson = """{"platform":"$PLATFORM","timestamp":"$timestamp","dId":"","vName":"$V_NAME"}"""
        val mac = Mac.getInstance(HMAC).apply { init(SecretKeySpec(salt.toByteArray(Charsets.UTF_8), HMAC)) }
        val hmacHex = mac.doFinal((path + body + timestamp + headerJson).toByteArray(Charsets.UTF_8)).toHex()
        val sign = MessageDigest.getInstance("MD5").digest(hmacHex.toByteArray(Charsets.UTF_8)).toHex()
        return linkedMapOf(
            "platform" to PLATFORM,
            "timestamp" to timestamp,
            "dId" to "",
            "vName" to V_NAME,
            "sign" to sign,
        )
    }

    private fun epochSeconds(): String = (System.currentTimeMillis() / 1000).toString()

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(Locale.ROOT, it) }

    private const val HMAC = "HmacSHA256"
}
