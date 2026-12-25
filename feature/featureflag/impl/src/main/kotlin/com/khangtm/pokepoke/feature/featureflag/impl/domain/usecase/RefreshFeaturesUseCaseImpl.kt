package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.RefreshFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import com.khangtm.pokepoke.feature.featureflag.impl.domain.userId
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class RefreshFeaturesUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : RefreshFeaturesUseCase {

    override suspend fun invoke(): AppResult<Unit> =
        repository.refresh(observeAuthState().first().userId()).toAppResult()
}
