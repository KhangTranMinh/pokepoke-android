package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** A forced value wins over the server one; without either (or when it cannot be read) the feature is off. */
internal class ObserveFeatureEnabledUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : ObserveFeatureEnabledUseCase {

    override fun invoke(feature: AppFeature): Flow<AppResult<Boolean>> =
        combine(repository.observeOverride(feature), repository.observeSaved(feature)) { forced, saved ->
            val enabled = (forced as? DataResult.Success)?.value ?: (saved as? DataResult.Success)?.value ?: false
            AppResult.Success(enabled) as AppResult<Boolean>
        }.distinctUntilChanged()
}
