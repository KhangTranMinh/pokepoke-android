package com.khangtm.pokepoke.feature.featureflag.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * Like [ObserveFeatureEnabledUseCase] but tells "off" from "never loaded": `null` when there is no saved value yet (or it
 * cannot be read).
 */
fun interface ObserveFeatureStateUseCase {
    operator fun invoke(feature: AppFeature): Flow<AppResult<Boolean?>>
}
