package com.khangtm.pokepoke.feature.pushnotification.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.BeforeLogoutAction
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushTokenRepository
import javax.inject.Inject

/** Removes the token from the server while the session can still ask for that. */
internal class PushTokenBeforeLogout @Inject constructor(
    private val repository: PushTokenRepository,
    private val installationIds: InstallationIdProvider,
) : BeforeLogoutAction {
    override suspend fun beforeLogout(): AppResult<Unit> {
        val installationId = (installationIds.get() as? DataResult.Success)?.value ?: return AppResult.Success(Unit)
        return repository.unregister(installationId).toAppResult()
    }
}
