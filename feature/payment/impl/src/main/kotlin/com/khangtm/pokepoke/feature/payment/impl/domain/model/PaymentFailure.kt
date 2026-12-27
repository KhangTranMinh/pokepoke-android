package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** `lastFailureCode`: why the latest charge was refused. [OTHER] is a code this version does not know. */
internal enum class PaymentFailure { CARD_DECLINED, INSUFFICIENT_FUNDS, CARD_EXPIRED, OTP_FAILED, OTHER }
