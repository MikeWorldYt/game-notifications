// Wording of each account-link screen; every link must carry the credential and non-endorsement notice.
package com.gamenotif.app.ui

data class LinkTexts(
    val title: String,
    val toggle: String,
    val description: String,
    val notice: String,
    val secretLabel: String,
    val replaceLabel: String,
    val pasteError: String,
    val save: String,
    val savedStatus: String,
    val sync: String,
    val remove: String,
    val stored: String,
    val none: String,
    val busy: String,
    // Whether a sync also rewrites the cap, so the edit screen refreshes that field too.
    val syncsCap: Boolean,
)

val HOYOLAB_TEXTS = LinkTexts(
    title = "HoYoLAB",
    toggle = "Read resin and Battery Charge from HoYoLAB",
    description = "Corrects Genshin Impact Original Resin and Zenless Zone Zero Battery Charge reminders when the app opens " +
        "or the connection returns. Read-only: only Real-Time Notes are read.",
    notice = "Your HoYoLAB cookies are account credentials. They are stored encrypted on this phone only and are never " +
        "synced or sent to the GameNotif server. HoYoverse does not officially endorse third-party tools; use at your own risk.",
    secretLabel = "Cookies (ltuid_v2, ltoken_v2)",
    replaceLabel = "Replace cookies (ltuid_v2, ltoken_v2)",
    pasteError = "Paste must contain ltuid_v2 and ltoken_v2",
    save = "Save cookies",
    savedStatus = "Cookies saved",
    sync = "Sync from HoYoLAB",
    remove = "Remove cookies",
    stored = "Cookies saved on this phone",
    none = "No cookies saved",
    busy = "Contacting HoYoLAB...",
    syncsCap = false,
)

val SKPORT_TEXTS = LinkTexts(
    title = "SKPORT",
    toggle = "Read Arknights: Endfield sanity from SKPORT",
    description = "Corrects Arknights: Endfield Sanity reminders (current value and the cap set by your Authority Level) " +
        "when the app opens or the connection returns. Read-only: only your game card is read.",
    notice = "Your SKPORT ACCOUNT_TOKEN is an account credential: anyone holding it can act as your account. It is stored " +
        "encrypted on this phone only and is never synced or sent to the GameNotif server. SKPORT and Hypergryph (GRYPHLINE) " +
        "do not officially endorse third-party tools; this uses an unofficial API at your own risk.",
    secretLabel = "ACCOUNT_TOKEN (browser cookie on skport.com)",
    replaceLabel = "Replace ACCOUNT_TOKEN",
    pasteError = "Paste the ACCOUNT_TOKEN cookie value",
    save = "Save token",
    savedStatus = "Token saved",
    sync = "Sync from SKPORT",
    remove = "Remove token",
    stored = "Token saved on this phone",
    none = "No token saved",
    busy = "Contacting SKPORT...",
    syncsCap = true,
)
