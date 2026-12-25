package com.khangtm.pokepoke.network

import androidx.appcompat.app.AppCompatDelegate
import okhttp3.Interceptor
import okhttp3.Response
import java.util.Locale

private const val MAX_DEVICE_NAME_LENGTH = 64
private const val FALLBACK_DEVICE_NAME = "Android"
private const val DEFAULT_LANGUAGE = "en"
private const val VIETNAMESE = "vi"

/**
 * Adds the headers every backend request carries (backend `docs/api.md`, top): `Accept-Language` (the language the
 * app is shown in, so server text and e-mails match it), `X-Device-Name` (shown in the list of signed-in
 * devices), `X-Installation-Id` (`docs/api.md` §13; left out when [installationId] cannot give one), `X-Session-Id` (the usage
 * session, `docs/api.md` §15; left out when [sessionId] gives none, i.e. the user turned sharing off), and `X-App-Platform` / `X-App-Version` (the server refuses versions that are too old with `426
 * update_required`, `docs/api.md` §12). [languageProvider] is read on every request, so a language change takes effect at once.
 * `Authorization` is not added here.
 */
internal class ClientHeadersInterceptor(
    private val languageProvider: () -> String,
    private val deviceName: String,
    private val appVersion: String,
    private val installationId: () -> String?,
    private val sessionId: () -> String?,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header(ACCEPT_LANGUAGE, languageProvider())
            .header(DEVICE_NAME, deviceName)
            .header(APP_PLATFORM, ANDROID_PLATFORM)
            .header(APP_VERSION, appVersion)
        installationId()?.let { request.header(INSTALLATION_ID, it) }
        sessionId()?.let { request.header(SESSION_ID, it) }
        return chain.proceed(request.build())
    }

    companion object {
        const val ACCEPT_LANGUAGE = "Accept-Language"
        const val DEVICE_NAME = "X-Device-Name"
        const val APP_PLATFORM = "X-App-Platform"
        const val APP_VERSION = "X-App-Version"
        const val INSTALLATION_ID = "X-Installation-Id"
        const val SESSION_ID = "X-Session-Id"
        private const val ANDROID_PLATFORM = "android"
    }
}

/** `vi` when the app language is Vietnamese, otherwise `en`. */
internal fun supportedLanguage(languageTag: String?): String =
    if (languageTag?.substringBefore('-')?.lowercase() == VIETNAMESE) VIETNAMESE else DEFAULT_LANGUAGE

/**
 * Language of the app UI: the per-app language when one is chosen, otherwise the device language; only `en` / `vi`
 * (anything else is `en`, the fallback of `:ui:translation`).
 */
internal fun currentAppLanguage(): String {
    val chosen = AppCompatDelegate.getApplicationLocales()
    val tag = if (chosen.isEmpty) Locale.getDefault().language else chosen[0]?.language
    return supportedLanguage(tag)
}

/** `Build.MANUFACTURER` + `Build.MODEL` (e.g. `Google Pixel 9`) as a header value: printable ASCII only, at most 64 characters. */
internal fun deviceNameOf(manufacturer: String?, model: String?): String {
    val name = listOfNotNull(manufacturer, model).joinToString(" ")
        .filter { it in ' '..'~' }
        .trim()
        .take(MAX_DEVICE_NAME_LENGTH)
        .trim()
    return name.ifEmpty { FALLBACK_DEVICE_NAME }
}
