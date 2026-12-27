package com.khangtm.pokepoke.feature.auth.api

import com.khangtm.pokepoke.core.common.AppResult

/** Used by the Sessions screen of the Me tab. `GET v1/me/sessions`: this device first, then the most recently used. */
fun interface GetSessionsUseCase {
    suspend operator fun invoke(): AppResult<List<DeviceSession>>
}
