// User-facing HoYoLAB failures; messages carry no cookie or account data so they are safe to show and store.
package com.gamenotif.app.hoyolab

import com.gamenotif.app.link.LinkException

enum class HoyolabError(val message: String) {
    NOT_LOGGED_IN("HoYoLAB cookies are invalid or expired. Copy them again from hoyolab.com."),
    NOTES_DISABLED("Real-Time Notes are off or the Battle Chronicle is private. Turn them on in HoYoLAB > Battle Chronicle > Settings."),
    VERIFICATION("HoYoLAB asks for a verification (captcha). Open your Battle Chronicle on hoyolab.com once, then try again."),
    RATE_LIMITED("Too many requests to HoYoLAB. Try again later."),
    NO_ACCOUNT("No Genshin Impact or Zenless Zone Zero account found on this HoYoLAB profile."),
    NETWORK("Could not reach HoYoLAB."),
    UNEXPECTED("HoYoLAB returned an unexpected answer.");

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
    LinkException(error.name, if (detail == null) error.message else "${error.message} ($detail)")
