package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.Quiz
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizBatch
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizDaily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizEmptyReason
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.AnswerQuizUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.GetQuizBatchUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.ObserveSecondsUntilUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Plays one batch quiz after the other (backend `docs/api.md` §16). The server decides everything that counts. */
@HiltViewModel
internal class QuizViewModel @Inject constructor(
    private val getQuizBatch: GetQuizBatchUseCase,
    private val answerQuiz: AnswerQuizUseCase,
    private val observeSecondsUntil: ObserveSecondsUntilUseCase,
    observeCreditBalance: ObserveCreditBalanceUseCase,
    refreshCredit: RefreshCreditUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    /** The quizzes of the batch after the one shown. */
    private val queue = ArrayDeque<Quiz>()
    private var daily: QuizDaily? = null

    /** The load, the answer or the countdown that owns the content: there is only ever one of them. */
    private var work: Job? = null

    /** The `resetsAt` already reloaded for: with a device clock ahead of the server the reload must not loop. */
    private var reloadedReset: Long? = null

    private var opening: Job? = null

    init {
        viewModelScope.launch {
            combine(observeCreditBalance(), observeFeatureEnabled(AppFeature.CREDIT_BALANCE)) { balance, enabled ->
                (balance as? AppResult.Success)?.value?.balance
                    ?.takeIf { (enabled as? AppResult.Success)?.value == true }
            }.collect { balance -> _uiState.update { it.copy(balance = balance) } }
        }
        // Signed out (the backend ended the session) or another user: the quiz on screen belongs to nobody any more.
        // Acted on only while on top: the session can also end on the Details page above the quiz.
        viewModelScope.launch {
            var openedBy: String? = null
            val userIds = observeAuthState()
                .map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId }
            combine(userIds, snapshotFlow { navigator.backStack.lastOrNull() }) { userId, top ->
                if (openedBy == null) openedBy = userId
                top == QuizNavKey && (userId == null || userId != openedBy)
            }.first { it }
            work?.cancel()
            navigator.execute(NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(QuizNavKey))))
        }
        // A failure shows nothing here: the Me tab marks the saved balance as not updated.
        viewModelScope.launch { refreshCredit() }
        load()
    }

    fun onAction(action: QuizUiAction) {
        val content = _uiState.value.content
        when (action) {
            // Only while on top: a second tap must not pop the screen below.
            QuizUiAction.Back -> if (isOnTop()) navigator.goBack()
            is QuizUiAction.Choose -> if (content is QuizContent.Question && content.accepts(action.optionId)) {
                send(content, action.optionId)
            }
            QuizUiAction.RetrySend -> {
                val failed = (content as? QuizContent.Question)?.answer as? AnswerState.SendFailed
                if (content is QuizContent.Question && failed != null) send(content, failed.optionId)
            }
            QuizUiAction.Next ->
                if (content is QuizContent.Question && content.answer is AnswerState.Revealed) showNext()
            QuizUiAction.ViewPokemon -> viewPokemon(content)
            QuizUiAction.Reload -> if (content is QuizContent.Error || content == QuizContent.DailyLimit(0)) load()
        }
    }

    private fun QuizContent.Question.accepts(optionId: Int): Boolean =
        answer == AnswerState.Choosing && optionId !in quiz.wrongOptionIds && quiz.options.any { it.id == optionId }

    /** The countdown stays up while the reload of the daily limit is on its way. */
    private fun load() {
        work?.cancel()
        if (_uiState.value.content !is QuizContent.DailyLimit) show(QuizContent.Loading)
        work = viewModelScope.launch {
            when (val result = getQuizBatch()) {
                is AppResult.Success -> start(result.value)
                is AppResult.Failure -> show(QuizContent.Error(result.error))
            }
        }
    }

    private fun start(batch: QuizBatch) {
        daily = batch.daily
        queue.clear()
        queue.addAll(batch.items)
        if (queue.isNotEmpty()) {
            showNext()
            return
        }
        // No reason given: the day's counters tell which it is.
        val reason = batch.emptyReason
            ?: if (batch.daily.used >= batch.daily.limit) QuizEmptyReason.DAILY_LIMIT else QuizEmptyReason.NO_QUIZ
        when (reason) {
            QuizEmptyReason.DAILY_LIMIT -> countDown(batch.daily.resetsAtEpochMillis)
            QuizEmptyReason.NO_QUIZ -> show(QuizContent.NoQuiz)
        }
    }

    /** The next quiz of the batch, or the next batch. */
    private fun showNext() {
        val quiz = queue.removeFirstOrNull()
        val counters = daily
        if (quiz == null || counters == null) {
            show(QuizContent.Loading)
            load()
            return
        }
        show(QuizContent.Question(quiz, counters, nextImageUrl = queue.firstOrNull()?.imageUrl))
    }

    /** The state says `Sending` before anything suspends, so a second tap finds no option to take. */
    private fun send(question: QuizContent.Question, optionId: Int) {
        show(question.copy(answer = AnswerState.Sending(optionId)))
        work = viewModelScope.launch {
            when (val result = answerQuiz(question.quiz.id, optionId)) {
                is AppResult.Success -> apply(question, optionId, result.value)
                is AppResult.Failure ->
                    show(question.copy(answer = AnswerState.SendFailed(optionId, result.error)))
            }
        }
    }

    private fun apply(question: QuizContent.Question, optionId: Int, outcome: AnswerOutcome) {
        if (outcome is AnswerOutcome.Scored) daily = outcome.daily
        when (outcome) {
            is AnswerOutcome.Retry -> show(
                question.copy(
                    quiz = question.quiz.copy(
                        attemptsLeft = outcome.attemptsLeft,
                        wrongOptionIds = question.quiz.wrongOptionIds + optionId,
                    ),
                    daily = outcome.daily,
                    answer = AnswerState.Choosing,
                ),
            )
            is AnswerOutcome.Finished -> show(
                question.copy(
                    daily = outcome.daily,
                    answer = AnswerState.Revealed(
                        chosenOptionId = optionId,
                        isCorrect = outcome.isCorrect,
                        correctOptionId = outcome.correctOptionId,
                        pokemon = outcome.pokemon,
                        creditEarned = outcome.creditEarned,
                    ),
                ),
            )
            AnswerOutcome.Unavailable -> showNext()
            is AnswerOutcome.DailyLimit -> {
                queue.clear()
                val resetsAt = outcome.resetsAtEpochMillis
                if (resetsAt != null) {
                    countDown(resetsAt)
                } else {
                    show(QuizContent.Loading)
                    load()
                }
            }
        }
    }

    /** At 0 the next batch is asked for, once per [resetsAt]; after that only the button does. */
    private fun countDown(resetsAt: Long) {
        work = viewModelScope.launch {
            observeSecondsUntil(resetsAt).collect { result ->
                if (result is AppResult.Success) show(QuizContent.DailyLimit(result.value))
            }
            if (reloadedReset != resetsAt) {
                reloadedReset = resetsAt
                load()
            }
        }
    }

    /** The quiz stays as it is underneath. A second tap while the interceptors run must not open Details twice. */
    private fun viewPokemon(content: QuizContent) {
        val revealed = (content as? QuizContent.Question)?.answer as? AnswerState.Revealed ?: return
        if (opening?.isActive == true || !isOnTop()) return
        navigator.execute(NavRequest.Push(DetailsNavKey(revealed.pokemon.id)))
        opening = viewModelScope.launch {
            snapshotFlow { navigator.backStack.lastOrNull() }.first { it != QuizNavKey }
        }
    }

    private fun show(content: QuizContent) = _uiState.update { it.copy(content = content) }

    private fun isOnTop(): Boolean = navigator.backStack.lastOrNull() == QuizNavKey
}
