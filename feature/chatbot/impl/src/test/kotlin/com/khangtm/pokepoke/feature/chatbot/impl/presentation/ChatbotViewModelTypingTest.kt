package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotReply
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.GetChatbotIntroUseCase
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.SendChatbotMessageUseCase
import com.khangtm.pokepoke.feature.chatbot.impl.intro
import com.khangtm.pokepoke.feature.chatbot.impl.reply
import com.khangtm.pokepoke.feature.chatbot.impl.signIn
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** The typing feeling, on the virtual clock. */
@OptIn(ExperimentalCoroutinesApi::class)
class ChatbotViewModelTypingTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val navigator = FakeNavigator(listOf(HomeNavKey, ChatbotNavKey))
    private var requestTakes = 0L
    private var result: AppResult<ChatbotReply> = AppResult.Success(reply("abcd"))

    private fun TestScope.viewModel(animations: Boolean = true): ChatbotViewModel {
        val vm = ChatbotViewModel(
            getChatbotIntro = GetChatbotIntroUseCase { AppResult.Success(intro) },
            sendChatbotMessage = SendChatbotMessageUseCase { _, _, _ ->
                delay(requestTakes)
                result
            },
            observeCreditBalance = ObserveCreditBalanceUseCase { flowOf(AppResult.Success(null)) },
            observeFeatureEnabled = ObserveFeatureEnabledUseCase { flowOf(AppResult.Success(true)) },
            observeAuthState = FakeAuthSession().apply { signIn("u1") }.observeAuthState,
            navigator = navigator,
        )
        vm.onAction(ChatbotUiAction.AnimationsAllowed(animations))
        runCurrent()
        return vm
    }

    private fun TestScope.ask(vm: ChatbotViewModel) {
        vm.onAction(ChatbotUiAction.Suggestion("type?"))
        runCurrent()
    }

    private fun TestScope.pass(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    private val ChatbotViewModel.state get() = uiState.value
    private val ChatbotViewModel.answers get() = state.items.filterIsInstance<ChatbotItem.Bot>().drop(1)

    @Test
    fun `typing is on screen for at least a second`() = runTest {
        val vm = viewModel()
        requestTakes = 100
        ask(vm)

        pass(TYPING_MIN_MS - 1)
        assertEquals(true, vm.state.isSending)
        assertEquals(0, vm.answers.size)

        pass(1)
        assertEquals(false, vm.state.isSending)
        assertEquals(1, vm.answers.size)
    }

    @Test
    fun `a slow answer is not held back any longer`() = runTest {
        val vm = viewModel()
        requestTakes = 3_000
        ask(vm)

        pass(3_000)

        assertEquals(1, vm.answers.size)
    }

    @Test
    fun `bubbles appear one after another and their text letter by letter`() = runTest {
        result = AppResult.Success(
            reply().copy(bubbles = listOf(ChatbotBubble.Text("abc"), ChatbotBubble.Image(25, ""), ChatbotBubble.Unknown("de"))),
        )
        val vm = viewModel()
        ask(vm)
        pass(TYPING_MIN_MS)
        val id = vm.answers.single().id
        assertEquals(Reveal(id, bubble = 0, letters = 0), vm.state.reveal)

        pass(LETTERS_TICK_MS)
        assertEquals(Reveal(id, 0, 2), vm.state.reveal)
        pass(LETTERS_TICK_MS)
        assertEquals(Reveal(id, 0, 3), vm.state.reveal)
        pass(BUBBLE_PAUSE_MS)
        assertEquals(Reveal(id, 1, 0), vm.state.reveal)
        pass(BUBBLE_PAUSE_MS)
        assertEquals(Reveal(id, 2, 0), vm.state.reveal)
        pass(LETTERS_TICK_MS)
        assertNull(vm.state.reveal)
    }

    @Test
    fun `with reduced motion everything is there at once, without waiting`() = runTest {
        val vm = viewModel(animations = false)

        ask(vm)

        assertEquals(1, vm.answers.size)
        assertNull(vm.state.reveal)
    }

    @Test
    fun `turning motion off completes the answer that is appearing`() = runTest {
        val vm = viewModel()
        ask(vm)
        pass(TYPING_MIN_MS)

        vm.onAction(ChatbotUiAction.AnimationsAllowed(false))
        advanceUntilIdle()

        assertNull(vm.state.reveal)
    }

    @Test
    fun `a new question completes the answer before it`() = runTest {
        result = AppResult.Success(reply("a long answer ".repeat(20)))
        val vm = viewModel()
        ask(vm)
        pass(TYPING_MIN_MS + LETTERS_TICK_MS)
        requestTakes = 5_000

        ask(vm)
        pass(LETTERS_TICK_MS)

        assertNull(vm.state.reveal)
    }

    @Test
    fun `opening a Pokemon completes the answer, once even when tapped twice, and nothing replays`() = runTest {
        result = AppResult.Success(reply("a long answer ".repeat(20)))
        val vm = viewModel()
        ask(vm)
        pass(TYPING_MIN_MS + LETTERS_TICK_MS)

        vm.onAction(ChatbotUiAction.OpenPokemon(25))
        vm.onAction(ChatbotUiAction.OpenPokemon(26))
        advanceUntilIdle()

        assertEquals(listOf(NavRequest.Push(DetailsNavKey(25))), navigator.requests)
        assertNull(vm.state.reveal)
    }

    @Test
    fun `an answer that arrives under another screen is complete when they come back`() = runTest {
        val vm = viewModel()
        requestTakes = 2_000
        ask(vm)
        navigator.execute(NavRequest.Push(DetailsNavKey(1)))

        pass(2_000)

        assertEquals(1, vm.answers.size)
        assertNull(vm.state.reveal)
    }

    @Test
    fun `a failure is shown without waiting out the typing time`() = runTest {
        result = AppResult.Failure(AppError.NoConnection)
        val vm = viewModel()

        ask(vm)

        assertEquals(false, vm.state.isSending)
    }
}
