package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Subscription
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionPlan
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.ui.common.UiMessage

internal sealed interface SubscriptionContent {
    data object Loading : SubscriptionContent
    data class Error(val error: AppError) : SubscriptionContent
    data class Loaded(
        val subscription: Subscription?,
        val plans: List<SubscriptionPlan>,
        val benefits: List<PlanBenefit>,
    ) : SubscriptionContent
}

internal data class SubscriptionUiState(
    val content: SubscriptionContent = SubscriptionContent.Loading,
    val payment: PaymentUiState = PaymentUiState(),
    /** Canceling, resuming or changing the plan. */
    val isWorking: Boolean = false,
    val showCancelConfirm: Boolean = false,
    /** Why the last of those was refused. */
    val message: UiMessage? = null,
)
