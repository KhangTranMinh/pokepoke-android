package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** A payment just created, with the page that pays it. The page knows nothing about the app. */
internal data class PaymentCheckout(val payment: Payment, val checkoutUrl: String)
