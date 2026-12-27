package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.FakePushTokenRepository
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.signIn
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncPushTokenUseCaseTest {

    private val session = FakeAuthSession()
    private val repository = FakePushTokenRepository()
    private var token: String? = "current"
    private var installationId: DataResult<String> = DataResult.Success("inst")

    private fun sync() = SyncPushTokenUseCaseImpl(repository, session.observeAuthState, { token }, { installationId })

    @Test
    fun `registers the current or the new token for the signed-in user`() = runTest {
        session.signIn("u1")

        sync()(newToken = null, afterSignIn = true)
        sync()(newToken = "fresh", afterSignIn = false)

        assertEquals(listOf("u1 inst current true", "u1 inst fresh false"), repository.registered)
    }

    @Test
    fun `does nothing signed out, without a token or without an installation id`() = runTest {
        assertEquals(AppResult.Success(Unit), sync()("fresh", false))
        session.signIn("u1")
        token = null
        sync()(null, false)
        installationId = DataResult.Failure(DataError.NotFound)
        sync()("fresh", false)

        assertEquals(emptyList<String>(), repository.registered)
    }
}
