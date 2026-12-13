// Blocking read-only calls to HoYoLAB's overseas Battle Chronicle; callers must run it off the main thread.
package com.gamenotif.app.hoyolab

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale

class HoyolabApi {
    data class Role(val game: HoyolabGame, val uid: String, val region: String)

    fun roles(cookies: String): List<Role> {
        val accountId = HoyolabCookies.accountId(cookies) ?: throw HoyolabException(HoyolabError.NOT_LOGGED_IN)
        val list = get("$CARD_URL/getGameRecordCard?uid=$accountId", cookies).optJSONArray("list") ?: return emptyList()
        return List(list.length()) { list.getJSONObject(it) }.mapNotNull { card ->
            val game = HoyolabGame.byGameId(card.optInt("game_id")) ?: return@mapNotNull null
            val uid = card.optString("game_role_id")
            val region = card.optString("region")
            if (uid.isEmpty() || region.isEmpty()) null else Role(game, uid, region)
        }
    }

    fun current(role: Role, cookies: String): Long {
        val query = "server=${encode(role.region)}&role_id=${encode(role.uid)}"
        return when (role.game) {
            HoyolabGame.GENSHIN -> get("$GENSHIN_URL/dailyNote?$query", cookies).getLong("current_resin")
            HoyolabGame.ZZZ -> get("$ZZZ_URL/note?$query", cookies)
                .getJSONObject("energy").getJSONObject("progress").getLong("current")
        }
    }

    private fun get(url: String, cookies: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("Cookie", cookies)
            connection.setRequestProperty("ds", dynamicSecret())
            connection.setRequestProperty("x-rpc-app_version", APP_VERSION)
            connection.setRequestProperty("x-rpc-client_type", CLIENT_TYPE)
            connection.setRequestProperty("x-rpc-language", LANGUAGE)
            connection.setRequestProperty("x-rpc-lang", LANGUAGE)
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", USER_AGENT)
            val code = connection.responseCode
            if (code !in 200..299) throw HoyolabException(HoyolabError.UNEXPECTED, "HTTP $code")
            val body = JSONObject(connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) })
            val retcode = body.optInt("retcode", Int.MIN_VALUE)
            if (retcode != 0) throw HoyolabException(HoyolabError.fromRetcode(retcode), "code $retcode")
            return body.optJSONObject("data") ?: throw HoyolabException(HoyolabError.UNEXPECTED, "no data")
        } finally {
            connection.disconnect()
        }
    }

    // Overseas DS header: "t,r,md5(salt=SALT&t=t&r=r)" with t in epoch seconds and r six random letters.
    private fun dynamicSecret(): String {
        val t = System.currentTimeMillis() / 1000
        val r = (1..6).map { LETTERS.random() }.joinToString("")
        val digest = MessageDigest.getInstance("MD5").digest("salt=$DS_SALT&t=$t&r=$r".toByteArray(Charsets.UTF_8))
        return "$t,$r,${digest.joinToString("") { "%02x".format(Locale.ROOT, it) }}"
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private companion object {
        const val CARD_URL = "https://bbs-api-os.hoyolab.com/game_record/card/wapi"
        const val GENSHIN_URL = "https://sg-public-api.hoyolab.com/event/game_record/genshin/api"
        const val ZZZ_URL = "https://sg-act-public-api.hoyolab.com/event/game_record_zzz/api/zzz"
        const val DS_SALT = "6s25p5ox5y14umn1p61aqyyvbvvl3lrt"
        const val APP_VERSION = "1.5.0"
        const val CLIENT_TYPE = "5"
        const val LANGUAGE = "en-us"
        const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36"
        const val LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
        const val TIMEOUT_MS = 15_000
    }
}
