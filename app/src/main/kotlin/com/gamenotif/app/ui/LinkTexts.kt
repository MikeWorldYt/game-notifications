// Wording of each account-link screen; every link must carry the credential and non-endorsement notice.
package com.gamenotif.app.ui

import androidx.annotation.StringRes
import com.gamenotif.app.R

data class LinkTexts(
    val title: String,
    @StringRes val toggle: Int,
    @StringRes val description: Int,
    @StringRes val notice: Int,
    @StringRes val signInHint: Int,
    @StringRes val secretLabel: Int,
    @StringRes val pasteError: Int,
    @StringRes val save: Int,
    @StringRes val sync: Int,
    @StringRes val busy: Int,
    // Whether a sync also rewrites the cap, so the edit screen refreshes that field too.
    val syncsCap: Boolean,
)

val HOYOLAB_TEXTS = LinkTexts(
    title = "HoYoLAB",
    toggle = R.string.link_auto_update,
    description = R.string.hoyolab_description,
    notice = R.string.hoyolab_notice,
    signInHint = R.string.link_sign_in_hint,
    secretLabel = R.string.hoyolab_secret_label,
    pasteError = R.string.hoyolab_paste_error,
    save = R.string.hoyolab_save,
    sync = R.string.hoyolab_sync,
    busy = R.string.hoyolab_busy,
    syncsCap = false,
)

val SKPORT_TEXTS = LinkTexts(
    title = "SKPORT",
    toggle = R.string.link_auto_update,
    description = R.string.skport_description,
    notice = R.string.skport_notice,
    signInHint = R.string.link_sign_in_hint,
    secretLabel = R.string.skport_secret_label,
    pasteError = R.string.skport_paste_error,
    save = R.string.skport_save,
    sync = R.string.skport_sync,
    busy = R.string.skport_busy,
    syncsCap = true,
)
