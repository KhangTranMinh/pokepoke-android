package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import javax.inject.Inject

/** Asks again because the plan changed: a request already on its way may carry the answer from before. */
internal fun interface ReloadAppearanceUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ReloadAppearanceUseCaseImpl @Inject constructor(
    private val repository: AppearanceRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ReloadAppearanceUseCase {
    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.refresh(userId, afterChange = true) { observeAuthState.currentUserId() }.toAppResult()
    }
}
