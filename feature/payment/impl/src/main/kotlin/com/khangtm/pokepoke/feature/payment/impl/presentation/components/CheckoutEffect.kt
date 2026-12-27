package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/** Opens the payment page [checkoutUrl] when there is one, and tells whether a browser took it. */
@Composable
internal fun CheckoutEffect(checkoutUrl: String?, onOpened: (Boolean) -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(checkoutUrl) {
        if (checkoutUrl != null) onOpened(openCheckout(context, checkoutUrl))
    }
}
