// A message produced outside the UI, resolved when shown so it follows a language change.
package com.gamenotif.app.l10n

import android.content.Context
import androidx.annotation.StringRes

data class UiText(@StringRes val res: Int, val args: List<Any> = emptyList()) {
    fun resolve(context: Context): String =
        if (args.isEmpty()) context.getString(res) else context.getString(res, *args.toTypedArray())
}
