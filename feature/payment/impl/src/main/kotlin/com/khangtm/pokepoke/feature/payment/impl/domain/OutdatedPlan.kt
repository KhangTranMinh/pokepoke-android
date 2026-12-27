package com.khangtm.pokepoke.feature.payment.impl.domain

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository

/** The backend codes that say the plan on screen is not the plan on the server any more. */
private val OUTDATED_PLAN_CODES = setOf("subscription_exists", "no_active_subscription", "payment_required")

internal val AppError.isOutdatedPlan: Boolean get() = this is AppError.Server && errorCode in OUTDATED_PLAN_CODES

internal val AppResult<*>.isOutdatedPlan: Boolean get() = this is AppResult.Failure && error.isOutdatedPlan

/** The server refused because the plan changed meanwhile: it is asked for again, and the refusal is still told. */
internal suspend fun <T> AppResult<T>.alsoReloadIfOutdated(
    repository: SubscriptionRepository,
    userId: String,
    observeAuthState: ObserveAuthStateUseCase,
): AppResult<T> {
    if (isOutdatedPlan) repository.refresh(userId) { observeAuthState.currentUserId() }
    return this
}
