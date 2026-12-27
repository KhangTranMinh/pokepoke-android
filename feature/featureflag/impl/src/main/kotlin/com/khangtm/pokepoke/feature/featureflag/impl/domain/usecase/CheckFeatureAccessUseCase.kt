package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import com.khangtm.pokepoke.feature.featureflag.impl.domain.userId
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Whether every gate has at least one of its [AppFeature]s on, for the screens about to open. Flags depend on the user, so right after a sign
 * in it first waits for the first load of this user to finish (starting it if nobody has), at most
 * [FEATURE_WAIT_MILLIS], then decides with whatever is saved. Once a load of this user has finished, also a failed one,
 * it decides at once: the interface is not blocked (backend `docs/api.md` §13.3).
 */
internal fun interface CheckFeatureAccessUseCase {
    suspend operator fun invoke(gates: Set<Set<AppFeature>>): AppResult<Boolean>
}

internal const val FEATURE_WAIT_MILLIS = 3_000L

internal class CheckFeatureAccessUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val observeFeatureEnabled: ObserveFeatureEnabledUseCase,
) : CheckFeatureAccessUseCase {

    override suspend fun invoke(gates: Set<Set<AppFeature>>): AppResult<Boolean> {
        val userId = observeAuthState().first().userId()
        if (userId != null) {
            val finished = (repository.hasFinishedLoad(userId).toAppResult() as? AppResult.Success)?.value == true
            // A failed or slow load is not an error here: the saved copy decides.
            if (!finished) withTimeoutOrNull(FEATURE_WAIT_MILLIS) { repository.refresh(userId) }
        }
        val enabled = gates.all { gate ->
            gate.any { (observeFeatureEnabled(it).first() as? AppResult.Success)?.value == true }
        }
        return AppResult.Success(enabled)
    }
}
