package com.khangtm.pokepoke.feature.inappmessage.api

import com.khangtm.pokepoke.core.common.AppResult

/** Saves the choice; returns what the server now holds. */
fun interface SetPromotionsEnabledUseCase {
    suspend operator fun invoke(enabled: Boolean): AppResult<Boolean>
}
