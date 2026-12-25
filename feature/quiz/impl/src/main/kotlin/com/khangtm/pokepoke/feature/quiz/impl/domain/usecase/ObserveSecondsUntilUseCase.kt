package com.khangtm.pokepoke.feature.quiz.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Whole seconds left until a moment, rounded up, once a second; completes after `0`. */
internal fun interface ObserveSecondsUntilUseCase {
    operator fun invoke(epochMillis: Long): Flow<AppResult<Long>>
}

internal class ObserveSecondsUntilUseCaseImpl @Inject constructor(
    private val clock: Clock,
) : ObserveSecondsUntilUseCase {
    override fun invoke(epochMillis: Long): Flow<AppResult<Long>> = flow {
        while (true) {
            // Read from the clock every time: a delay does not count the time the device sleeps.
            val left = (epochMillis - clock.nowMillis()).coerceAtLeast(0)
            val seconds = (left + SECOND_MILLIS - 1) / SECOND_MILLIS
            emit(AppResult.Success(seconds))
            if (seconds == 0L) break
            delay(left - (seconds - 1) * SECOND_MILLIS)
        }
    }

    private companion object {
        const val SECOND_MILLIS = 1_000L
    }
}
