package com.khangtm.pokepoke.feature.payment.impl.domain.model

/**
 * A payment without a result, kept on the device so one that succeeds after the app was closed is still noticed. The
 * user is not reminded of it: the server keeps at most one open and lets it expire (backend `docs/api.md` §19.2).
 */
internal data class PendingPayment(val userId: String, val paymentId: String, val credits: Int? = null)
