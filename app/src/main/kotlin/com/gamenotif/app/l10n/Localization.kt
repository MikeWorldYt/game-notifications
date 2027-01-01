// Puts the chosen language on a context, because the activity, receivers and workers would otherwise follow the device.
package com.gamenotif.app.l10n

import android.content.Context
import android.content.res.Configuration
import com.gamenotif.app.data.LanguageSettings
import java.util.Locale

fun Context.localized(): Context {
    val config = Configuration(resources.configuration)
    config.setLocale(LanguageSettings(this).language.locale)
    return createConfigurationContext(config)
}

val Context.appLocale: Locale get() = resources.configuration.locales[0]
