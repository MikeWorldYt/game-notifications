// User-facing HoYoLAB failures; their details carry no cookie or account data so they are safe to show and store.
package com.gamenotif.app.hoyolab

import com.gamenotif.app.link.LinkException
import com.gamenotif.app.link.LinkMessage
import com.gamenotif.app.link.LinkStatus

enum class HoyolabError(val message: LinkMessage) {
    NOT_LOGGED_IN(LinkMessage.HOYOLAB_NOT_LOGGED_IN),
    NOTES_DISABLED(LinkMessage.HOYOLAB_NOTES_DISABLED),
    VERIFICATION(LinkMessage.HOYOLAB_VERIFICATION),
    RATE_LIMITED(LinkMessage.HOYOLAB_RATE_LIMITED),
    NO_ACCOUNT(LinkMessage.HOYOLAB_NO_ACCOUNT),
    NETWORK(LinkMessage.HOYOLAB_NETWORK),
    UNEXPECTED(LinkMessage.HOYOLAB_UNEXPECTED);

    companion object {
        // Codes as documented by the open-source genshin.py client; anything else is reported as unexpected.
        fun fromRetcode(code: Int): HoyolabError = when (code) {
            10001, -100, 10103 -> NOT_LOGGED_IN
            10102, 10104 -> NOTES_DISABLED
            1034, 5003, 10035, 10041 -> VERIFICATION
            10101, 1028, -110, -3006, -500004 -> RATE_LIMITED
            -10002 -> NO_ACCOUNT
            else -> UNEXPECTED
        }
    }
}

class HoyolabException(val error: HoyolabError, detail: String? = null) :
    LinkException(error.name, LinkStatus(error.message, detail.orEmpty()))
