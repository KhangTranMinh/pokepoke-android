package com.khangtm.pokepoke.feature.chat.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.chat.impl.FakeChat
import com.khangtm.pokepoke.feature.chat.impl.intro
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetChatIntroUseCaseTest {

    private val chat = FakeChat()
    private val useCase = GetChatIntroUseCaseImpl(chat.repository, chat.balanceSaver)

    @Test
    fun `returns the intro and saves its balance`() = runTest {
        assertEquals(AppResult.Success(intro), useCase())
        assertEquals(listOf(intro.creditBalance), chat.saved)
    }

    @Test
    fun `signed out in the meantime, nothing is saved`() = runTest {
        chat.whileRequesting = { chat.signOut() }

        useCase()

        assertEquals(emptyList<Int>(), chat.saved)
    }
}
