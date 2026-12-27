package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appearance.api.Appearance
import com.khangtm.pokepoke.feature.appearance.api.ObserveAppearanceUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class ObserveAppearanceUseCaseImpl @Inject constructor(
    private val observeDetails: ObserveAppearanceDetailsUseCase,
) : ObserveAppearanceUseCase {
    override fun invoke(): Flow<AppResult<Appearance?>> = observeDetails().map { result ->
        when (result) {
            is AppResult.Success -> AppResult.Success(result.value?.appearance)
            is AppResult.Failure -> result
        }
    }.distinctUntilChanged()
}
