// Wording of each account-link screen; every link must carry the credential and non-endorsement notice.
package com.gamenotif.app.ui

data class LinkTexts(
    val title: String,
    val toggle: String,
    val description: String,
    val notice: String,
    val signInHint: String,
    val secretLabel: String,
    val pasteError: String,
    val save: String,
    val savedStatus: String,
    val sync: String,
    val busy: String,
    // Whether a sync also rewrites the cap, so the edit screen refreshes that field too.
    val syncsCap: Boolean,
)

private const val SIGN_IN_HINT = "Google or Apple sign-in often does not work here; use your email or username and password."

val HOYOLAB_TEXTS = LinkTexts(
    title = "HoYoLAB",
    toggle = "Update automatically when the app opens",
    description = "Keeps your Genshin Impact Original Resin and Zenless Zone Zero Battery Charge reminders matched to the " +
        "real in-game value. It only reads your Real-Time Notes and never changes anything in your account.",
    notice = "You sign in on the official HoYoLAB website. The app keeps only the login session, encrypted on this phone, " +
        "and never sends it to the GameNotif server. This is not an official HoYoverse tool; use it at your own risk.",
    signInHint = SIGN_IN_HINT,
    secretLabel = "Cookies (ltuid_v2, ltoken_v2, ltmid_v2)",
    pasteError = "Paste must contain ltuid_v2 and ltoken_v2",
    save = "Save cookies",
    savedStatus = "Account connected",
    sync = "Sync from HoYoLAB",
    busy = "Contacting HoYoLAB...",
    syncsCap = false,
)

val SKPORT_TEXTS = LinkTexts(
    title = "SKPORT",
    toggle = "Update automatically when the app opens",
    description = "Keeps your Arknights: Endfield Sanity reminders matched to the real in-game value and cap. It only " +
        "reads your game card and never changes anything in your account.",
    notice = "You sign in on the official SKPORT website. The app keeps only the login session, encrypted on this phone, " +
        "and never sends it to the GameNotif server. This is not an official SKPORT or GRYPHLINE tool; use it at your own risk.",
    signInHint = SIGN_IN_HINT,
    secretLabel = "ACCOUNT_TOKEN (browser cookie on skport.com)",
    pasteError = "Paste the ACCOUNT_TOKEN cookie value",
    save = "Save token",
    savedStatus = "Account connected",
    sync = "Sync from SKPORT",
    busy = "Contacting SKPORT...",
    syncsCap = true,
)
