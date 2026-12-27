package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject

internal class RefreshAppearanceUseCaseImpl @Inject constructor(
    private val repository: AppearanceRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : RefreshAppearanceUseCase {
    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.refresh(userId, afterChange = false) { observeAuthState.currentUserId() }.toAppResult()
    }
}
