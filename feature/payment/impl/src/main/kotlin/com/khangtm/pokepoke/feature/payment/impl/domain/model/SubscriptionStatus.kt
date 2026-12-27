package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** `subscription.status` of backend `docs/api.md` §19.3; [UNKNOWN] is shown but offers no action. */
internal enum class SubscriptionStatus { ACTIVE, CANCELED, PAST_DUE, EXPIRED, UNKNOWN }
