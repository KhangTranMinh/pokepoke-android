package com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.chatbot.impl.FakeChatbot
import com.khangtm.pokepoke.feature.chatbot.impl.reply
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SendChatbotMessageUseCaseTest {

    private val chatbot = FakeChatbot()
    private val useCase = SendChatbotMessageUseCaseImpl(chatbot.repository, chatbot.balanceSaver)

    @Test
    fun `passes the question on and saves the balance of the answer`() = runTest {
        chatbot.reply = DataResult.Success(reply(balance = 7))

        assertEquals(AppResult.Success(reply(balance = 7)), useCase("id-1", "hi", "ctx"))

        assertEquals(listOf(Triple("id-1", "hi", "ctx")), chatbot.sent)
        assertEquals(listOf(7), chatbot.saved)
    }

    @Test
    fun `a failure saves nothing`() = runTest {
        chatbot.reply = DataResult.Failure(DataError.Network.NoConnection)

        assertEquals(AppResult.Failure(AppError.NoConnection), useCase("id-1", "hi", ""))
        assertEquals(emptyList<Int>(), chatbot.saved)
    }

    @Test
    fun `the balance of another user is not saved as this one's`() = runTest {
        chatbot.whileRequesting = { chatbot.signIn("u2") }

        useCase("id-1", "hi", "")

        assertEquals(emptyList<Int>(), chatbot.saved)
    }
}
