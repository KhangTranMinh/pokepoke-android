package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.feature.payment.impl.domain.alsoReloadIfOutdated
import com.khangtm.pokepoke.feature.payment.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject

/** Turns the renewal of a canceled plan on again. */
internal interface ResumeSubscriptionUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ResumeSubscriptionUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ResumeSubscriptionUseCase {
    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.resume(userId) { observeAuthState.currentUserId() }.toAppResult()
            .alsoReloadIfOutdated(repository, userId, observeAuthState)
    }
}
