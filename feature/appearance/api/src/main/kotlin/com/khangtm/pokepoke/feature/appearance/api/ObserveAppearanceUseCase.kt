package com.khangtm.pokepoke.feature.appearance.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** The saved copy of the signed-in user, there before any request; null when signed out or nothing is saved. */
fun interface ObserveAppearanceUseCase {
    operator fun invoke(): Flow<AppResult<Appearance?>>
}
