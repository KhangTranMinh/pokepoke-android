package com.khangtm.pokepoke.feature.shop.impl.presentation

import com.khangtm.pokepoke.core.common.AppError

/** A press on "buy" that got no payment; trying again sends the same [requestId], so it cannot pay twice. */
internal data class PurchaseFailure(val requestId: String, val productId: String, val error: AppError)
