package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import com.khangtm.pokepoke.feature.appearance.impl.domain.userId
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** The saved copy of whoever is signed in now, with what the picker offers. */
internal fun interface ObserveAppearanceDetailsUseCase {
    operator fun invoke(): Flow<AppResult<AppearanceDetails?>>
}

internal class ObserveAppearanceDetailsUseCaseImpl @Inject constructor(
    private val repository: AppearanceRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ObserveAppearanceDetailsUseCase {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun invoke(): Flow<AppResult<AppearanceDetails?>> =
        observeAuthState().map { it.userId() }.distinctUntilChanged().flatMapLatest { userId ->
            if (userId == null) flowOf(AppResult.Success(null)) else repository.observe(userId).toAppResult()
        }
}
