package com.khangtm.pokepoke.feature.chat.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.chat.impl.FakeChat
import com.khangtm.pokepoke.feature.chat.impl.reply
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SendChatMessageUseCaseTest {

    private val chat = FakeChat()
    private val useCase = SendChatMessageUseCaseImpl(chat.repository, chat.balanceSaver)

    @Test
    fun `passes the question on and saves the balance of the answer`() = runTest {
        chat.reply = DataResult.Success(reply(balance = 7))

        assertEquals(AppResult.Success(reply(balance = 7)), useCase("id-1", "hi", "ctx"))

        assertEquals(listOf(Triple("id-1", "hi", "ctx")), chat.sent)
        assertEquals(listOf(7), chat.saved)
    }

    @Test
    fun `a failure saves nothing`() = runTest {
        chat.reply = DataResult.Failure(DataError.Network.NoConnection)

        assertEquals(AppResult.Failure(AppError.NoConnection), useCase("id-1", "hi", ""))
        assertEquals(emptyList<Int>(), chat.saved)
    }

    @Test
    fun `the balance of another user is not saved as this one's`() = runTest {
        chat.whileRequesting = { chat.signIn("u2") }

        useCase("id-1", "hi", "")

        assertEquals(emptyList<Int>(), chat.saved)
    }
}
