package com.khangtm.pokepoke.feature.featureflag.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** Emits the saved value at once, then every change. Nothing saved yet or unreadable → `Success(false)`. */
fun interface ObserveFeatureEnabledUseCase {
    operator fun invoke(feature: AppFeature): Flow<AppResult<Boolean>>
}
