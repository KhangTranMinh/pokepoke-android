package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri

/**
 * Opens the payment page in a Custom Tab; a phone whose browser has none shows it in the browser itself (the same
 * intent). False when nothing can show it. [context] is the context of the Activity.
 */
internal fun openCheckout(context: Context, url: String): Boolean = try {
    CustomTabsIntent.Builder().build().launchUrl(context, url.toUri())
    true
} catch (e: ActivityNotFoundException) {
    false
}
