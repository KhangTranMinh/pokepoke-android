package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.GetChatbotIntroUseCase
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.SendChatbotMessageUseCase
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** "Typing" is on screen at least this long, so an answer does not just snap in. */
internal const val TYPING_MIN_MS = 1_000L

/** Two letters per tick: about 100 a second. */
internal const val LETTERS_TICK_MS = 20L
private const val LETTERS_PER_TICK = 2

/** Between one bubble of an answer and the next. */
internal const val BUBBLE_PAUSE_MS = 250L

/**
 * The conversation with the bot (backend `docs/api.md` §17). The server decides the answer, the price and the balance;
 * nothing is stored, so closing the screen loses the conversation.
 */
@HiltViewModel
internal class ChatbotViewModel @Inject constructor(
    private val getChatbotIntro: GetChatbotIntroUseCase,
    private val sendChatbotMessage: SendChatbotMessageUseCase,
    observeCreditBalance: ObserveCreditBalanceUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatbotUiState())
    val uiState: StateFlow<ChatbotUiState> = _uiState.asStateFlow()

    /** The last question asked; its [id] stays the same however often it is sent. */
    private data class Question(val id: String, val text: String, val itemId: Int)

    private var question: Question? = null

    /** Of the latest answer; empty before the first. */
    private var context = ""

    private var itemCount = 0
    private var loading: Job? = null
    private var sending: Job? = null
    private var opening: Job? = null
    private var revealing: Job? = null

    /** Off until the screen says the system allows motion. */
    private var animationsAllowed = false

    init {
        viewModelScope.launch {
            combine(observeCreditBalance(), observeFeatureEnabled(AppFeature.CREDIT_BALANCE)) { balance, enabled ->
                (balance as? AppResult.Success)?.value?.balance
                    ?.takeIf { (enabled as? AppResult.Success)?.value == true }
            }.collect { balance -> _uiState.update { it.copy(balance = balance) } }
        }
        viewModelScope.launch {
            combine(ChatbotAction.entries.map { action -> observeFeatureEnabled(action.feature()).map { action to it } }) { flags ->
                flags.filter { (_, enabled) -> (enabled as? AppResult.Success)?.value == true }
                    .map { it.first }
                    .toSet()
            }.collect { actions -> _uiState.update { it.copy(availableActions = actions) } }
        }
        // Signed out (the backend ended the session) or another user: this conversation belongs to nobody any more.
        // Acted on only while on top: the session can also end on a screen above the chatbot.
        viewModelScope.launch {
            var openedBy: String? = null
            val userIds = observeAuthState()
                .map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId }
            combine(userIds, snapshotFlow { navigator.backStack.lastOrNull() }) { userId, top ->
                if (openedBy == null) openedBy = userId
                top == ChatbotNavKey && (userId == null || userId != openedBy)
            }.first { it }
            sending?.cancel()
            navigator.execute(NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(ChatbotNavKey))))
        }
        loadIntro()
    }

    fun onAction(action: ChatbotUiAction) {
        val state = _uiState.value
        when (action) {
            // Only while on top: a second tap must not pop the screen below.
            ChatbotUiAction.Back -> if (isOnTop()) navigator.goBack()
            ChatbotUiAction.ReloadIntro -> if (state.intro is IntroState.Error) loadIntro()
            is ChatbotUiAction.DraftChanged -> _uiState.update { it.copy(draft = action.text) }
            ChatbotUiAction.Send -> if (state.canSend) {
                val text = state.draft.trim()
                _uiState.update { it.copy(draft = "") }
                ask(text)
            }
            is ChatbotUiAction.Suggestion ->
                if (state.intro == IntroState.Ready && !state.isSending) ask(action.text)
            ChatbotUiAction.Retry -> retry()
            ChatbotUiAction.AskAgain -> askAgain()
            is ChatbotUiAction.Open -> if (action.action in state.availableActions) open(action.action.target())
            is ChatbotUiAction.OpenPokemon -> open(DetailsNavKey(action.id))
            is ChatbotUiAction.AnimationsAllowed -> {
                animationsAllowed = action.allowed
                if (!action.allowed) finishReveal()
            }
        }
    }

    private fun loadIntro() {
        if (loading?.isActive == true) return
        _uiState.update { it.copy(intro = IntroState.Loading) }
        loading = viewModelScope.launch {
            when (val result = getChatbotIntro()) {
                is AppResult.Success -> {
                    val intro = result.value
                    val greeting = ChatbotItem.Bot(++itemCount, intro.bubbles, intro.suggestions)
                    _uiState.update {
                        it.copy(intro = IntroState.Ready, items = listOf(greeting), creditCost = intro.creditCost)
                    }
                }
                is AppResult.Failure -> _uiState.update { it.copy(intro = IntroState.Error(result.error)) }
            }
        }
    }

    /** A new question gets a new id. A question that was not sent was never answered: it leaves the conversation. */
    private fun ask(text: String) {
        val asked = Question(UUID.randomUUID().toString(), text, ++itemCount)
        question = asked
        _uiState.update { state ->
            val kept = state.items.filterNot { it is ChatbotItem.User && it.status is SendStatus.Failed }
            state.copy(items = kept + ChatbotItem.User(asked.itemId, text, SendStatus.Sending))
        }
        deliver(asked)
    }

    private fun retry() {
        val asked = question ?: return
        val failed = _uiState.value.items.any {
            it.id == asked.itemId && it is ChatbotItem.User && it.status is SendStatus.Failed
        }
        if (failed) resend(asked, _uiState.value.items)
    }

    /** The server keeps no "out of credit" answer: the same id now gets the real one, charged once. */
    private fun askAgain() {
        val asked = question ?: return
        val items = _uiState.value.items
        val last = items.lastOrNull() as? ChatbotItem.Bot ?: return
        if (last.actions.isNotEmpty()) resend(asked, items.dropLast(1))
    }

    private fun resend(asked: Question, items: List<ChatbotItem>) {
        _uiState.update { it.copy(items = items.withStatus(asked.itemId, SendStatus.Sending)) }
        deliver(asked)
    }

    /** The state says `Sending` before anything suspends, so a second tap cannot send another one. */
    private fun deliver(asked: Question) {
        finishReveal()
        sending = viewModelScope.launch {
            val typing = if (animationsAllowed) launch { delay(TYPING_MIN_MS) } else null
            when (val result = sendChatbotMessage(asked.id, asked.text, context)) {
                is AppResult.Success -> {
                    typing?.join()
                    val reply = result.value
                    context = reply.context
                    val answer = ChatbotItem.Bot(++itemCount, reply.bubbles, reply.suggestions, reply.actions)
                    // An answer nobody is looking at is complete when they come back.
                    val animate = animationsAllowed && isOnTop() && answer.bubbles.isNotEmpty()
                    _uiState.update {
                        it.copy(
                            items = it.items.withStatus(asked.itemId, SendStatus.Sent) + answer,
                            reveal = if (animate) Reveal(answer.id, bubble = 0, letters = 0) else null,
                        )
                    }
                    if (animate) reveal(answer)
                }
                is AppResult.Failure -> {
                    typing?.cancel()
                    _uiState.update {
                        it.copy(items = it.items.withStatus(asked.itemId, SendStatus.Failed(result.error)))
                    }
                }
            }
        }
    }

    /** Bubble after bubble, the text of each letter by letter. Lives here, so a rotation goes on, never starts over. */
    private fun reveal(answer: ChatbotItem.Bot) {
        revealing = viewModelScope.launch {
            answer.bubbles.forEachIndexed { index, bubble ->
                if (index > 0) {
                    delay(BUBBLE_PAUSE_MS)
                    show(Reveal(answer.id, index, letters = 0))
                }
                val letters = bubble.typedText()?.let { graphemeEnds(it).size } ?: 0
                var shown = 0
                while (shown < letters) {
                    delay(LETTERS_TICK_MS)
                    shown = minOf(shown + LETTERS_PER_TICK, letters)
                    show(Reveal(answer.id, index, shown))
                }
            }
            show(null)
        }
    }

    private fun show(reveal: Reveal?) = _uiState.update { it.copy(reveal = reveal) }

    /** A new question, another screen on top or reduced motion: the answer is complete at once. */
    private fun finishReveal() {
        revealing?.cancel()
        show(null)
    }

    private fun ChatbotBubble.typedText(): String? = when (this) {
        is ChatbotBubble.Text -> text
        is ChatbotBubble.Unknown -> fallbackText
        else -> null
    }

    private fun List<ChatbotItem>.withStatus(itemId: Int, status: SendStatus): List<ChatbotItem> =
        map { if (it is ChatbotItem.User && it.id == itemId) it.copy(status = status) else it }

    /** The conversation stays underneath. A second tap while the interceptors run must not open the screen twice. */
    private fun open(target: NavKey) {
        if (opening?.isActive == true || !isOnTop()) return
        finishReveal()
        navigator.execute(NavRequest.Push(target))
        opening = viewModelScope.launch {
            snapshotFlow { navigator.backStack.lastOrNull() }.first { it != ChatbotNavKey }
        }
    }

    private fun isOnTop(): Boolean = navigator.backStack.lastOrNull() == ChatbotNavKey
}

/** The screen of each action button. */
private fun ChatbotAction.target(): NavKey = when (this) {
    ChatbotAction.OPEN_QUIZ -> QuizNavKey
    ChatbotAction.OPEN_TOPUP -> CreditNavKey
}

private fun ChatbotAction.feature(): AppFeature = when (this) {
    ChatbotAction.OPEN_QUIZ -> AppFeature.QUIZ
    ChatbotAction.OPEN_TOPUP -> AppFeature.TOPUP
}
