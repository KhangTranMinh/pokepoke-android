package com.khangtm.pokepoke.feature.auth.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Extension point (Hilt `@IntoSet`): something that needs the session and has to happen before the logout call, such as
 * telling the server to stop sending to this device. It gets a short time, together with the others; a failure or a
 * timeout is ignored and the sign-out goes on. A session the server ended does not come here, only to [SessionCleaner].
 */
fun interface BeforeLogoutAction {
    suspend fun beforeLogout(): AppResult<Unit>
}
