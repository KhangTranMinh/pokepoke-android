package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.compose.runtime.snapshots.Snapshot
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatIntro
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatReply
import com.khangtm.pokepoke.feature.chat.impl.domain.usecase.GetChatIntroUseCase
import com.khangtm.pokepoke.feature.chat.impl.domain.usecase.SendChatMessageUseCase
import com.khangtm.pokepoke.feature.chat.impl.intro
import com.khangtm.pokepoke.feature.chat.impl.reply
import com.khangtm.pokepoke.feature.chat.impl.signIn
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val auth = FakeAuthSession().apply { signIn("u1") }
    private val balance = MutableStateFlow<AppResult<CreditBalance?>>(AppResult.Success(CreditBalance(20, false)))
    private val flags = AppFeature.entries.associateWith { MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true)) }
    private val navigator = FakeNavigator(listOf(HomeNavKey, ChatNavKey))

    /** Each call waits for the test. */
    private val intros = mutableListOf<CompletableDeferred<AppResult<ChatIntro>>>()
    private val replies = mutableListOf<CompletableDeferred<AppResult<ChatReply>>>()
    private val sent = mutableListOf<Triple<String, String, String>>()

    private fun TestScope.viewModel(loadIntro: Boolean = true): ChatViewModel {
        val vm = ChatViewModel(
            getChatIntro = GetChatIntroUseCase {
                CompletableDeferred<AppResult<ChatIntro>>().also { intros += it }.await()
            },
            sendChatMessage = SendChatMessageUseCase { id, text, context ->
                sent += Triple(id, text, context)
                CompletableDeferred<AppResult<ChatReply>>().also { replies += it }.await()
            },
            observeCreditBalance = ObserveCreditBalanceUseCase { balance },
            observeFeatureEnabled = ObserveFeatureEnabledUseCase { flags.getValue(it) },
            observeAuthState = auth.observeAuthState,
            navigator = navigator,
        )
        runCurrent()
        if (loadIntro) {
            intros.last().complete(AppResult.Success(intro))
            runCurrent()
        }
        return vm
    }

    private fun TestScope.act(vm: ChatViewModel, action: ChatUiAction) {
        vm.onAction(action)
        runCurrent()
    }

    private fun TestScope.send(vm: ChatViewModel, text: String) {
        act(vm, ChatUiAction.DraftChanged(text))
        act(vm, ChatUiAction.Send)
    }

    private fun TestScope.answered(value: ChatReply = reply()) {
        replies.last().complete(AppResult.Success(value))
        runCurrent()
    }

    private fun TestScope.failed() {
        replies.last().complete(AppResult.Failure(AppError.NoConnection))
        runCurrent()
    }

    private val ChatViewModel.state get() = uiState.value
    private val ChatViewModel.questions get() = state.items.filterIsInstance<ChatItem.User>()

    @Test
    fun `loads the greeting, the suggestions and the price, with the saved balance`() = runTest {
        val vm = viewModel(loadIntro = false)
        assertEquals(IntroState.Loading, vm.state.intro)

        intros.last().complete(AppResult.Success(intro))
        runCurrent()

        assertEquals(IntroState.Ready, vm.state.intro)
        assertEquals(listOf(ChatItem.Bot(1, intro.bubbles, intro.suggestions)), vm.state.items)
        assertEquals(intro.suggestions, vm.state.suggestions)
        assertEquals(1, vm.state.creditCost)
        assertEquals(20, vm.state.balance)
    }

    @Test
    fun `a failed intro can be retried, once at a time`() = runTest {
        val vm = viewModel(loadIntro = false)
        intros.last().complete(AppResult.Failure(AppError.NoConnection))
        runCurrent()
        assertEquals(IntroState.Error(AppError.NoConnection), vm.state.intro)

        act(vm, ChatUiAction.ReloadIntro)
        act(vm, ChatUiAction.ReloadIntro)

        assertEquals(2, intros.size)
        intros.last().complete(AppResult.Success(intro))
        runCurrent()
        assertEquals(IntroState.Ready, vm.state.intro)
    }

    @Test
    fun `nothing is sent before the intro`() = runTest {
        val vm = viewModel(loadIntro = false)

        send(vm, "hi")
        act(vm, ChatUiAction.Suggestion("type?"))

        assertTrue(sent.isEmpty())
    }

    @Test
    fun `the balance is hidden while the flag is off`() = runTest {
        val vm = viewModel()

        flags.getValue(AppFeature.CREDIT_BALANCE).value = AppResult.Success(false)
        runCurrent()

        assertEquals(null, vm.state.balance)
    }

    @Test
    fun `sends the trimmed draft with a new uuid, one question at a time`() = runTest {
        val vm = viewModel()

        send(vm, "  what type?  ")

        assertEquals("", vm.state.draft)
        assertTrue(vm.state.isSending)
        val (id, text, context) = sent.single()
        assertEquals("what type?", text)
        assertEquals("", context)
        assertEquals(36, id.length)
        assertEquals(id, UUID.fromString(id).toString())

        send(vm, "another")
        act(vm, ChatUiAction.Suggestion("type?"))
        assertEquals(1, sent.size)
        assertEquals("another", vm.state.draft)

        answered(reply("electric"))
        assertEquals(SendStatus.Sent, vm.questions.single().status)
        assertEquals(listOf("more?"), vm.state.suggestions)
        assertTrue(vm.state.canSend)
    }

    @Test
    fun `the context of the latest answer goes with the next question, which has its own id`() = runTest {
        val vm = viewModel()
        send(vm, "one")
        answered(reply(context = "ctx-1"))

        send(vm, "two")
        answered(reply(context = "ctx-2"))
        send(vm, "three")

        assertEquals(listOf("", "ctx-1", "ctx-2"), sent.map { it.third })
        assertEquals(3, sent.map { it.first }.toSet().size)
    }

    @Test
    fun `a suggestion is sent as typed and leaves the draft alone`() = runTest {
        val vm = viewModel()
        act(vm, ChatUiAction.DraftChanged("half typed"))

        act(vm, ChatUiAction.Suggestion("type?"))

        assertEquals("type?", sent.single().second)
        assertEquals("half typed", vm.state.draft)
    }

    @Test
    fun `only 1 to 200 code points after trimming can be sent`() = runTest {
        val vm = viewModel()
        val pokeball = String(Character.toChars(0x1F534)) // two chars, one code point

        send(vm, "   ")
        send(vm, "a".repeat(201))
        send(vm, pokeball.repeat(201))
        assertTrue(sent.isEmpty())
        assertEquals(201, vm.state.draftLength)
        assertEquals(false, vm.state.canSend)

        send(vm, "  " + pokeball.repeat(200) + "  ")

        assertEquals(pokeball.repeat(200), sent.single().second)
    }

    @Test
    fun `a retry sends the same id, text and context again`() = runTest {
        val vm = viewModel()
        send(vm, "one")
        answered(reply(context = "ctx-1"))
        send(vm, "two")
        failed()
        assertEquals(SendStatus.Failed(AppError.NoConnection), vm.questions.last().status)
        assertEquals(listOf("more?"), vm.state.suggestions)

        act(vm, ChatUiAction.Retry)
        act(vm, ChatUiAction.Retry)

        assertEquals(3, sent.size)
        assertEquals(sent[1], sent[2])
        assertEquals(SendStatus.Sending, vm.questions.last().status)
        answered()
        assertEquals(listOf("one", "two"), vm.questions.map { it.text })
        assertEquals(SendStatus.Sent, vm.questions.last().status)
    }

    @Test
    fun `a new question drops the one that was not sent and gets its own id`() = runTest {
        val vm = viewModel()
        send(vm, "lost")
        failed()

        send(vm, "next")

        assertEquals(listOf("next"), vm.questions.map { it.text })
        assertNotEquals(sent[0].first, sent[1].first)
        act(vm, ChatUiAction.Retry)
        assertEquals(2, sent.size)
    }

    @Test
    fun `after an answer with actions the same question can be asked again with the same id`() = runTest {
        val vm = viewModel()
        send(vm, "stats?")
        answered(reply("no credit", context = "", suggestions = emptyList(), actions = listOf(ChatAction.OPEN_QUIZ)))

        act(vm, ChatUiAction.AskAgain)

        assertEquals(sent[0].first, sent[1].first)
        assertEquals(2, vm.state.items.size)
        answered(reply("here are the stats"))
        assertEquals(3, vm.state.items.size)
        act(vm, ChatUiAction.AskAgain)
        assertEquals(2, sent.size)
    }

    @Test
    fun `an action is offered only while its flag is on`() = runTest {
        flags.getValue(AppFeature.TOPUP).value = AppResult.Success(false)
        val vm = viewModel()
        assertEquals(setOf(ChatAction.OPEN_QUIZ), vm.state.availableActions)

        act(vm, ChatUiAction.Open(ChatAction.OPEN_TOPUP))
        assertTrue(navigator.requests.isEmpty())

        flags.getValue(AppFeature.QUIZ).value = AppResult.Success(false)
        runCurrent()
        assertEquals(emptySet<ChatAction>(), vm.state.availableActions)
        act(vm, ChatUiAction.Open(ChatAction.OPEN_QUIZ))
        assertTrue(navigator.requests.isEmpty())
    }

    @Test
    fun `the top-up button opens the Credit page while its flag is on`() = runTest {
        flags.getValue(AppFeature.TOPUP).value = AppResult.Success(true)
        val vm = viewModel()
        assertTrue(ChatAction.OPEN_TOPUP in vm.state.availableActions)

        act(vm, ChatUiAction.Open(ChatAction.OPEN_TOPUP))

        assertEquals(listOf<NavRequest>(NavRequest.Push(CreditNavKey)), navigator.requests)
    }

    @Test
    fun `opens the quiz once, above the chat, and back closes only the chat on top`() = runTest {
        val vm = viewModel()

        act(vm, ChatUiAction.Open(ChatAction.OPEN_QUIZ))
        Snapshot.sendApplyNotifications()
        runCurrent()
        act(vm, ChatUiAction.Open(ChatAction.OPEN_QUIZ))
        act(vm, ChatUiAction.Back)

        assertEquals(listOf<NavRequest>(NavRequest.Push(QuizNavKey)), navigator.requests)
        assertEquals(0, navigator.backCount)
        navigator.goBack()
        act(vm, ChatUiAction.Back)
        assertEquals(listOf(HomeNavKey), navigator.backStack)
    }

    @Test
    fun `a lost session while on top goes to Login and back to the chat`() = runTest {
        viewModel()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()

        assertEquals(
            listOf<NavRequest>(NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(ChatNavKey)))),
            navigator.requests,
        )
    }

    @Test
    fun `another user while a screen is above waits until the chat is on top`() = runTest {
        viewModel()
        navigator.execute(NavRequest.Push(QuizNavKey))
        Snapshot.sendApplyNotifications()

        auth.signIn("u2")
        runCurrent()
        assertEquals(1, navigator.requests.size)

        navigator.goBack()
        Snapshot.sendApplyNotifications()
        runCurrent()

        assertTrue(navigator.requests.last() is NavRequest.ReplaceTop)
    }
}
