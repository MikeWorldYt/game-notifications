// Blocking JSON calls to the SKPORT and Gryphline hosts; callers run it off the main thread and never log headers or bodies.
package com.gamenotif.app.skport

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal object SkportHttp {
    fun get(url: String, headers: Map<String, String> = emptyMap()): JSONObject = request("GET", url, headers, null)

    fun post(url: String, body: JSONObject, headers: Map<String, String> = emptyMap()): JSONObject =
        request("POST", url, headers, body.toString())

    private fun request(method: String, url: String, headers: Map<String, String>, body: String?): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            (BASE_HEADERS + headers).forEach { (name, value) -> connection.setRequestProperty(name, value) }
            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_UNAUTHORIZED) throw SkportException(SkportError.SESSION_EXPIRED)
            if (code !in 200..299) throw SkportException(SkportError.UNEXPECTED, "HTTP $code")
            return JSONObject(connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) })
        } finally {
            connection.disconnect()
        }
    }

    private const val TIMEOUT_MS = 15_000
    private val BASE_HEADERS = mapOf(
        "Accept" to "application/json",
        "Content-Type" to "application/json",
        "Origin" to "https://game.skport.com",
        "Referer" to "https://game.skport.com/",
        "sk-language" to "en",
        "x-language" to "en-us",
        "User-Agent" to "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36",
    )
}
