package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** A forced value wins over the server one. */
internal class ObserveFeatureStateUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : ObserveFeatureStateUseCase {

    override fun invoke(feature: AppFeature): Flow<AppResult<Boolean?>> =
        combine(repository.observeOverride(feature), repository.observeSaved(feature)) { forced, saved ->
            val enabled = (forced as? DataResult.Success)?.value ?: (saved as? DataResult.Success)?.value
            AppResult.Success(enabled) as AppResult<Boolean?>
        }.distinctUntilChanged()
}
