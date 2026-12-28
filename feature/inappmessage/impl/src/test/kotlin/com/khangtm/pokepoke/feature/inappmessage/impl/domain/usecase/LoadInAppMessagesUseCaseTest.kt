package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageRepository
import com.khangtm.pokepoke.feature.inappmessage.impl.message
import com.khangtm.pokepoke.feature.inappmessage.impl.signedIn
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoadInAppMessagesUseCaseTest {

    private val calls = mutableListOf<String>()
    private val auth = FakeAuthSession()
    private var messages = emptyList<InAppMessage>()
    private val repository = object : InAppMessageRepository {
        override suspend fun getMessages() = DataResult.Success(messages).also { calls += "get" }
        override suspend fun getShownIds(userId: String) = DataResult.Success(setOf("seen"))
        override suspend fun record(userId: String, messageId: String, action: InAppMessageAction) = DataResult.Success(Unit)
        override suspend fun flush(userId: String, currentUserId: suspend () -> String?) =
            DataResult.Success(Unit).also { calls += "flush $userId" }
    }
    private val load = LoadInAppMessagesUseCaseImpl(
        repository, auth.observeAuthState, Clock { Instant.parse("2027-01-01T00:00:00Z").toEpochMilli() },
    )

    private suspend fun loaded() = (load() as AppResult.Success).value.map { it.id }

    @Test
    fun `sends first, then leaves out what was shown and what expired`() = runTest {
        auth.state.value = signedIn("u1")
        messages = listOf(
            message("seen"),
            message("old", expiresAt = Instant.parse("2027-01-01T00:00:00Z")),
            message("new"),
        )

        assertEquals(listOf("new"), loaded())
        assertEquals(listOf("flush u1", "get"), calls)
    }

    @Test
    fun `signed out nothing is asked`() = runTest {
        assertEquals(emptyList<String>(), loaded())
        assertEquals(emptyList<String>(), calls)
    }
}
