package com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.chatbot.impl.FakeChatbot
import com.khangtm.pokepoke.feature.chatbot.impl.intro
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetChatbotIntroUseCaseTest {

    private val chatbot = FakeChatbot()
    private val useCase = GetChatbotIntroUseCaseImpl(chatbot.repository, chatbot.balanceSaver)

    @Test
    fun `returns the intro and saves its balance`() = runTest {
        assertEquals(AppResult.Success(intro), useCase())
        assertEquals(listOf(intro.creditBalance), chatbot.saved)
    }

    @Test
    fun `signed out in the meantime, nothing is saved`() = runTest {
        chatbot.whileRequesting = { chatbot.signOut() }

        useCase()

        assertEquals(emptyList<Int>(), chatbot.saved)
    }
}
