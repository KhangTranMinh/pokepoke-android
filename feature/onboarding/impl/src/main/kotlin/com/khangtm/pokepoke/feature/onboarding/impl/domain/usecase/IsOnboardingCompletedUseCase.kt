package com.khangtm.pokepoke.feature.onboarding.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.onboarding.impl.domain.repository.OnboardingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Whether the user already went through (or skipped) onboarding. */
internal fun interface IsOnboardingCompletedUseCase {
    suspend operator fun invoke(): AppResult<Boolean>
}

internal class IsOnboardingCompletedUseCaseImpl @Inject constructor(
    private val repository: OnboardingRepository,
) : IsOnboardingCompletedUseCase {
    override suspend fun invoke(): AppResult<Boolean> = repository.observeCompleted().first().toAppResult()
}
