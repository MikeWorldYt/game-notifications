// Blocking HTTP calls to the sync endpoints; callers must run it off the main thread.
package com.gamenotif.app.sync

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SyncException(message: String) : Exception(message)

class SyncApi(private val config: SyncConfig) {
    fun pull(since: Long): List<TaskDto> = parse(request("GET", "/sync?since=$since", null))

    fun push(tasks: List<TaskDto>): List<TaskDto> {
        val body = JSONObject().put("tasks", JSONArray(tasks.map { it.toJson() })).toString()
        return parse(request("POST", "/sync", body))
    }

    private fun parse(response: String): List<TaskDto> {
        val array = JSONObject(response).getJSONArray("tasks")
        return List(array.length()) { array.getJSONObject(it).toTaskDto() }
    }

    private fun request(method: String, path: String, body: String?): String {
        val connection = URL(config.baseUrl + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("Authorization", "Bearer ${config.token}")
            connection.setRequestProperty("Accept", "application/json")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            if (code !in 200..299) throw SyncException("Server answered HTTP $code")
            return connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
    }
}
