package com.khangtm.pokepoke.feature.pushnotification.impl.notification

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate

/** A service has no activity, so the per-app language is applied by hand (Android 13+ does it for the whole app). */
internal fun Context.inAppLanguage(): Context {
    val locales = AppCompatDelegate.getApplicationLocales()
    val first = (if (locales.isEmpty) null else locales[0]) ?: return this
    return createConfigurationContext(Configuration(resources.configuration).apply { setLocale(first) })
}
