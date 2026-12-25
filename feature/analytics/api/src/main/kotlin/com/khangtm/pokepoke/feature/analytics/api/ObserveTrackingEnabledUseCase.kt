package com.khangtm.pokepoke.feature.analytics.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** The user's "share usage data" switch (on by default), not the server flag. */
fun interface ObserveTrackingEnabledUseCase {
    operator fun invoke(): Flow<AppResult<Boolean>>
}
