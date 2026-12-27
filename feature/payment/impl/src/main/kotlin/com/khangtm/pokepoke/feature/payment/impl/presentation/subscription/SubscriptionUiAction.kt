package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction

internal sealed interface SubscriptionUiAction {
    data object OpenTransactions : SubscriptionUiAction
    data object Back : SubscriptionUiAction
    data object Reload : SubscriptionUiAction

    /** The screen came to the front, also back from the payment page. */
    data object Resumed : SubscriptionUiAction
    data object Paused : SubscriptionUiAction
    data class Payment(val action: PaymentUiAction) : SubscriptionUiAction

    /** Asks before canceling. */
    data object Cancel : SubscriptionUiAction
    data object ConfirmCancel : SubscriptionUiAction
    data object DismissCancel : SubscriptionUiAction
    data object Resume : SubscriptionUiAction

    /** From the next period on; the current plan drops a waiting change. */
    data class ChangePlan(val planId: PlanId) : SubscriptionUiAction
    data object MessageShown : SubscriptionUiAction
}
