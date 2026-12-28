package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.FakeCrmPushHistory
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.signIn
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RecordCrmPushOpenedUseCaseTest {

    private val session = FakeAuthSession()
    private val events = mutableListOf<AnalyticsEvent>()
    private val record = RecordCrmPushOpenedUseCaseImpl(
        FakeCrmPushHistory(),
        session.observeAuthState,
        TrackEventUseCase {
            events += it
            AppResult.Success(Unit)
        },
    )

    @Test
    fun `records push_opened with the message id once`() = runTest {
        session.signIn("u1")

        record("a", "u1")
        record("a", "u1")

        assertEquals(listOf(AnalyticsEvent("push_opened", mapOf("messageId" to "a"))), events)
    }

    @Test
    fun `nothing is recorded signed out or for another user`() = runTest {
        record("a", "u1")
        session.signIn("u2")
        record("a", "u1")

        assertEquals(emptyList<AnalyticsEvent>(), events)
    }
}
