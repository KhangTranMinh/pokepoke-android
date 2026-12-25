package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import com.khangtm.pokepoke.feature.featureflag.impl.domain.userId
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Loads the flags unless the last successful load was for the current user and less than [FEATURE_MAX_AGE_MILLIS] ago
 * (backend `docs/api.md` §13.3, coming to the foreground).
 */
internal fun interface RefreshStaleFeaturesUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal const val FEATURE_MAX_AGE_MILLIS = 5 * 60 * 1000L

internal class RefreshStaleFeaturesUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val clock: Clock,
) : RefreshStaleFeaturesUseCase {

    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState().first().userId()
        val last = (repository.getLastRefresh().toAppResult() as? AppResult.Success)?.value
        val fresh = last != null && last.userId == userId && clock.nowMillis() - last.atMillis in 0 until FEATURE_MAX_AGE_MILLIS
        return if (fresh) AppResult.Success(Unit) else repository.refresh(userId).toAppResult()
    }
}
