// Read-only Arknights: Endfield calls on SKPORT; blocking, so callers must run it off the main thread.
package com.gamenotif.app.skport

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

class SkportApi(token: () -> String) {
    data class Role(val roleId: String, val serverId: String)

    // fullAt is the UTC epoch second when stamina reaches the cap, when SKPORT sends it.
    data class Stamina(val current: Long, val max: Long, val fullAt: Long?)

    private val session = SkportSession(token)

    fun role(): Role {
        val apps = session.signedGet(BINDING_PATH, "").optJSONArray("list").objects()
        val bindings = apps.filter { it.optString("appCode") == APP_CODE_ENDFIELD }
            .flatMap { it.optJSONArray("bindingList").objects() }
        val candidates = bindings.mapNotNull { it.optJSONObject("defaultRole") } +
            bindings.flatMap { it.optJSONArray("roles").objects() }
        return candidates.firstNotNullOfOrNull { role ->
            val roleId = role.optString("roleId")
            val serverId = role.optString("serverId")
            if (roleId.isEmpty() || serverId.isEmpty()) null else Role(roleId, serverId)
        } ?: throw SkportException(SkportError.NO_ROLE)
    }

    fun stamina(role: Role): Stamina {
        val query = "roleId=${encode(role.roleId)}&serverId=${encode(role.serverId)}"
        val gameRole = mapOf("sk-game-role" to "${GAME_ID}_${role.roleId}_${role.serverId}")
        val dungeon = session.signedGet(DETAIL_PATH, query, gameRole).optJSONObject("detail")?.optJSONObject("dungeon")
            ?: throw SkportException(SkportError.UNEXPECTED, "no stamina")
        val current = dungeon.number("curStamina") ?: throw SkportException(SkportError.UNEXPECTED, "no stamina")
        val max = dungeon.number("maxStamina") ?: throw SkportException(SkportError.UNEXPECTED, "no stamina cap")
        // Community docs do not state the unit; a 13-digit value is taken as millis.
        val fullAt = dungeon.number("maxTs")?.takeIf { it > 0 }?.let { if (it > MILLIS_THRESHOLD) it / 1000 else it }
        return Stamina(current, max, fullAt)
    }

    // SKPORT sends some numbers as strings, so both forms are accepted.
    private fun JSONObject.number(key: String): Long? = optString(key).trim().toLongOrNull()

    private fun JSONArray?.objects(): List<JSONObject> =
        if (this == null) emptyList() else List(length()) { optJSONObject(it) }.filterNotNull()

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private companion object {
        const val BINDING_PATH = "/api/v1/game/player/binding"
        const val DETAIL_PATH = "/api/v1/game/endfield/card/detail"
        const val APP_CODE_ENDFIELD = "endfield"
        const val GAME_ID = 3
        const val MILLIS_THRESHOLD = 100_000_000_000L
    }
}
