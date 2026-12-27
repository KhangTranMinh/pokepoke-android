package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.appearance.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.SaveOutcome
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject

internal fun interface SaveAppearanceUseCase {
    suspend operator fun invoke(change: AppearanceChange): AppResult<SaveOutcome>
}

internal class SaveAppearanceUseCaseImpl @Inject constructor(
    private val repository: AppearanceRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : SaveAppearanceUseCase {
    override suspend fun invoke(change: AppearanceChange): AppResult<SaveOutcome> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(SaveOutcome.Saved)
        return repository.save(userId, change) { observeAuthState.currentUserId() }.toAppResult()
    }
}
