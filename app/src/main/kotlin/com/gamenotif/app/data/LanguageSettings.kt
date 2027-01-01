// App-local UI language, English unless the user picks another one, whatever the device language is.
package com.gamenotif.app.data

import android.content.Context
import androidx.annotation.StringRes
import com.gamenotif.app.R
import java.util.Locale

enum class AppLanguage(val tag: String, @StringRes val label: Int) {
    ENGLISH("en", R.string.language_english),
    SPANISH("es", R.string.language_spanish),
    ;

    val locale: Locale get() = Locale.forLanguageTag(tag)
}

class LanguageSettings(context: Context) {
    private val prefs = context.getSharedPreferences("language_settings", Context.MODE_PRIVATE)

    var language: AppLanguage
        get() {
            val tag = prefs.getString(KEY_TAG, null)
            return AppLanguage.entries.firstOrNull { it.tag == tag } ?: AppLanguage.ENGLISH
        }
        set(value) = prefs.edit().putString(KEY_TAG, value.tag).apply()

    private companion object {
        const val KEY_TAG = "tag"
    }
}
