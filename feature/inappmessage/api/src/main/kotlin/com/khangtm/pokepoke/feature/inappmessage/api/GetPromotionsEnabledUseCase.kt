package com.khangtm.pokepoke.feature.inappmessage.api

import com.khangtm.pokepoke.core.common.AppResult

/** Whether the signed-in user wants promotional messages (backend `docs/api.md` §21.3); kept by the server only. */
fun interface GetPromotionsEnabledUseCase {
    suspend operator fun invoke(): AppResult<Boolean>
}
