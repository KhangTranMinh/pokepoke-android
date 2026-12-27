package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

internal class ObserveThemeIdUseCaseImpl @Inject constructor(
    private val observeDetails: ObserveAppearanceDetailsUseCase,
    private val observeFeatureEnabled: ObserveFeatureEnabledUseCase,
) : ObserveThemeIdUseCase {
    override fun invoke(): Flow<AppResult<String?>> =
        combine(observeDetails(), observeFeatureEnabled(AppFeature.APPEARANCE)) { saved, enabled ->
            when {
                (enabled as? AppResult.Success)?.value != true -> AppResult.Success(null)
                saved is AppResult.Failure -> saved
                else -> AppResult.Success((saved as AppResult.Success).value?.appearance?.effective?.themeId)
            }
        }.distinctUntilChanged()
}
