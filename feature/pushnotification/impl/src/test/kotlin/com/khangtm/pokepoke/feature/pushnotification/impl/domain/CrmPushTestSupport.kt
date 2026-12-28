package com.khangtm.pokepoke.feature.pushnotification.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.model.PushRegistration
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.CrmPushHistoryRepository
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushTokenRepository

internal fun FakeAuthSession.signIn(userId: String) {
    state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))
}

internal class FakeCrmPushHistory : CrmPushHistoryRepository {
    private val received = mutableSetOf<String>()
    private val opened = mutableSetOf<String>()

    override suspend fun markReceived(messageId: String) = DataResult.Success(received.add(messageId))

    override suspend fun markOpened(messageId: String) = DataResult.Success(opened.add(messageId))
}

internal class FakePushTokenRepository : PushTokenRepository {
    val registered = mutableListOf<String>()

    override suspend fun register(
        registration: PushRegistration,
        afterSignIn: Boolean,
        currentUserId: suspend () -> String?,
    ): DataResult<Unit> {
        registered += "${registration.userId} ${registration.installationId} ${registration.token} $afterSignIn"
        return DataResult.Success(Unit)
    }

    override suspend fun unregister(installationId: String) = DataResult.Success(Unit)

    override suspend fun forget() = DataResult.Success(Unit)
}
