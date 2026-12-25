package com.khangtm.pokepoke.feature.featureflag.api

import com.khangtm.pokepoke.core.common.AppResult

/** Loads the flags of the current user from the server and saves them. A failure keeps the saved copy. */
fun interface RefreshFeaturesUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}
