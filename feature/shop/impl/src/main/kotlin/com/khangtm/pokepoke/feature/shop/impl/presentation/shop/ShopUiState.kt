package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import com.khangtm.pokepoke.feature.shop.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.credit.api.CreditBalance

internal sealed interface ShopPacks {
    data object Loading : ShopPacks
    data class Error(val error: AppError) : ShopPacks
    data class Loaded(val packs: List<CreditPack>) : ShopPacks
}

internal data class ShopUiState(
    val packs: ShopPacks = ShopPacks.Loading,
    /** Null while the `credit_balance` flag is off or nothing is saved. */
    val balance: CreditBalance? = null,
    /** The `subscription` flag: a way to the plans. */
    val showSubscription: Boolean = false,
    val payment: PaymentUiState = PaymentUiState(),
)
