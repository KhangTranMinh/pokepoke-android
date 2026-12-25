package com.khangtm.pokepoke.feature.onboarding.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.onboarding.impl.domain.repository.OnboardingRepository
import javax.inject.Inject

/** Remembers that onboarding is done, so it is not shown again. */
internal fun interface CompleteOnboardingUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class CompleteOnboardingUseCaseImpl @Inject constructor(
    private val repository: OnboardingRepository,
) : CompleteOnboardingUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.markCompleted().toAppResult()
}
