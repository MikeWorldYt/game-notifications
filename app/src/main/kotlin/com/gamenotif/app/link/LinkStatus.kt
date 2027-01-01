// Account link results are stored as codes, so the saved last status is shown in the current language.
package com.gamenotif.app.link

import android.content.Context
import androidx.annotation.AnyRes
import com.gamenotif.app.R

enum class LinkMessage(@AnyRes val res: Int, val takesDetail: Boolean = false) {
    ACCOUNT_CONNECTED(R.string.link_connected_status),
    SYNCED(R.plurals.link_synced),
    HOYOLAB_MISSING(R.string.hoyolab_missing),
    HOYOLAB_CONNECTED(R.string.hoyolab_connected_games, takesDetail = true),
    HOYOLAB_NO_TARGET(R.string.hoyolab_no_target),
    HOYOLAB_NOT_LOGGED_IN(R.string.hoyolab_error_login),
    HOYOLAB_NOTES_DISABLED(R.string.hoyolab_error_notes),
    HOYOLAB_VERIFICATION(R.string.hoyolab_error_verification),
    HOYOLAB_RATE_LIMITED(R.string.hoyolab_error_rate),
    HOYOLAB_NO_ACCOUNT(R.string.hoyolab_error_account),
    HOYOLAB_NETWORK(R.string.hoyolab_error_network),
    HOYOLAB_UNEXPECTED(R.string.hoyolab_error_unexpected),
    SKPORT_MISSING(R.string.skport_missing),
    SKPORT_CONNECTED(R.string.skport_connected),
    SKPORT_NO_TARGET(R.string.skport_no_target),
    SKPORT_TOKEN_INVALID(R.string.skport_error_token),
    SKPORT_SESSION_EXPIRED(R.string.skport_error_session),
    SKPORT_NO_ROLE(R.string.skport_error_role),
    SKPORT_NETWORK(R.string.skport_error_network),
    SKPORT_UNEXPECTED(R.string.skport_error_unexpected),
}

// detail is the count for SYNCED, the format argument when the message takes one, or a technical suffix.
data class LinkStatus(val message: LinkMessage, val detail: String = "") {
    fun resolve(context: Context): String = when {
        message == LinkMessage.SYNCED -> {
            val count = detail.toIntOrNull() ?: 0
            context.resources.getQuantityString(message.res, count, count)
        }
        message.takesDetail -> context.getString(message.res, detail)
        detail.isEmpty() -> context.getString(message.res)
        else -> "${context.getString(message.res)} ($detail)"
    }

    fun encode(): String = "${message.name}|$detail"

    companion object {
        fun decode(raw: String): LinkStatus? {
            val name = raw.substringBefore('|')
            val message = LinkMessage.entries.firstOrNull { it.name == name } ?: return null
            return LinkStatus(message, raw.substringAfter('|', ""))
        }
    }
}
