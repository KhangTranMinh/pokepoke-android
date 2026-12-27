package com.khangtm.pokepoke.feature.appearance.api

import com.khangtm.pokepoke.core.common.AppResult

/** Asks the server again and saves the answer. Does nothing when signed out. */
fun interface RefreshAppearanceUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}
