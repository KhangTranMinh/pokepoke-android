package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.FakeCrmPushHistory
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.signIn
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ReceiveCrmPushUseCaseTest {

    private val session = FakeAuthSession()
    private val receive = ReceiveCrmPushUseCaseImpl(FakeCrmPushHistory(), session.observeAuthState)

    @Test
    fun `a push while signed out is ignored and not remembered`() = runTest {
        assertEquals(AppResult.Success(null), receive("a"))
        session.signIn("u1")
        assertEquals(AppResult.Success("u1"), receive("a"))
    }

    @Test
    fun `a repeated message is ignored`() = runTest {
        session.signIn("u1")
        receive("a")

        assertEquals(AppResult.Success(null), receive("a"))
    }
}
