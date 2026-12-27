package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transformLatest

/** The server renews with a job that runs every 10 seconds: ask a little after the moment. */
internal const val DEADLINE_SLACK_MILLIS = 2_000L
internal const val MIN_RELOAD_WAIT_MILLIS = 10_000L

/**
 * While collected: asks the server for the plan again just after its period or grace time ends, and every 10 seconds as
 * long as the answer is still past that moment. The app never decides by itself that a plan has ended.
 */
internal interface FollowPlanDeadlineUseCase {
    operator fun invoke(): Flow<AppResult<Unit>>
}

internal class FollowPlanDeadlineUseCaseImpl @Inject constructor(
    private val observeSubscription: ObserveSubscriptionUseCase,
    private val refreshSubscription: RefreshSubscriptionUseCase,
    private val clock: Clock,
) : FollowPlanDeadlineUseCase {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun invoke(): Flow<AppResult<Unit>> = observeSubscription().transformLatest { plan ->
        val deadline = (plan as? AppResult.Success)?.value?.subscription?.deadline?.toEpochMilli() ?: return@transformLatest
        while (true) {
            delay(maxOf(deadline - clock.nowMillis() + DEADLINE_SLACK_MILLIS, MIN_RELOAD_WAIT_MILLIS))
            emit(refreshSubscription())
        }
    }
}
