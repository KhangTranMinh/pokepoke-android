package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import javax.inject.Inject

/** The server refused a feature (`403 feature_disabled`): save it as off. Null = a feature this version does not know. */
internal fun interface DisableFeatureUseCase {
    suspend operator fun invoke(feature: AppFeature?): AppResult<Unit>
}

internal class DisableFeatureUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : DisableFeatureUseCase {

    override suspend fun invoke(feature: AppFeature?): AppResult<Unit> = repository.disable(feature).toAppResult()
}
