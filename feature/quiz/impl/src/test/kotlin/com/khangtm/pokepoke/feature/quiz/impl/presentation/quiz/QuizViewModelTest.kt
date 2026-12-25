package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz

import androidx.compose.runtime.snapshots.Snapshot
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import com.khangtm.pokepoke.feature.quiz.impl.batch
import com.khangtm.pokepoke.feature.quiz.impl.daily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizBatch
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizEmptyReason
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.AnswerQuizUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.GetQuizBatchUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.ObserveSecondsUntilUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.finished
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components.countdown
import com.khangtm.pokepoke.feature.quiz.impl.quiz
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val auth = FakeAuthSession().apply { signIn("u1") }
    private val balance = MutableStateFlow<AppResult<CreditBalance?>>(AppResult.Success(CreditBalance(20, false)))
    private val creditFlag = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true))
    private var refreshCount = 0
    private val navigator = FakeNavigator(listOf(ExploreNavKey, QuizNavKey))

    /** Each load / answer waits for the test. */
    private val loads = mutableListOf<CompletableDeferred<AppResult<QuizBatch>>>()
    private val answers = mutableListOf<CompletableDeferred<AppResult<AnswerOutcome>>>()
    private val sent = mutableListOf<Pair<Long, Int>>()

    private fun FakeAuthSession.signIn(userId: String) {
        state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "ash@example.com", "Ash", 0L)))
    }

    private fun TestScope.viewModel(): QuizViewModel {
        val vm = QuizViewModel(
            getQuizBatch = GetQuizBatchUseCase {
                CompletableDeferred<AppResult<QuizBatch>>().also { loads += it }.await()
            },
            answerQuiz = AnswerQuizUseCase { quizId, optionId ->
                sent += quizId to optionId
                CompletableDeferred<AppResult<AnswerOutcome>>().also { answers += it }.await()
            },
            observeSecondsUntil = ObserveSecondsUntilUseCaseImpl(Clock { currentTime }),
            observeCreditBalance = ObserveCreditBalanceUseCase { balance },
            refreshCredit = RefreshCreditUseCase {
                refreshCount++
                AppResult.Success(Unit)
            },
            observeFeatureEnabled = ObserveFeatureEnabledUseCase { feature ->
                assertEquals(AppFeature.CREDIT_BALANCE, feature)
                creditFlag
            },
            observeAuthState = auth.observeAuthState,
            navigator = navigator,
        )
        runCurrent()
        return vm
    }

    private fun TestScope.loaded(batch: QuizBatch) {
        loads.last().complete(AppResult.Success(batch))
        runCurrent()
    }

    private fun TestScope.answered(outcome: AnswerOutcome) {
        answers.last().complete(AppResult.Success(outcome))
        runCurrent()
    }

    private fun TestScope.failed(error: AppError = AppError.NoConnection) {
        answers.last().complete(AppResult.Failure(error))
        runCurrent()
    }

    private fun TestScope.act(vm: QuizViewModel, action: QuizUiAction) {
        vm.onAction(action)
        runCurrent()
    }

    private val QuizViewModel.content get() = uiState.value.content
    private val QuizViewModel.question get() = content as QuizContent.Question

    @Test
    fun `shows the first quiz of the batch with the balance of the server and fetches the next silhouette`() = runTest {
        val vm = viewModel()
        assertEquals(QuizContent.Loading, vm.content)

        loaded(batch(1, 2, daily = daily(used = 3)))

        assertEquals(QuizContent.Question(quiz(1), daily(used = 3), nextImageUrl = quiz(2).imageUrl), vm.content)
        assertEquals(20, vm.uiState.value.balance)
        assertEquals(1, refreshCount)
    }

    @Test
    fun `the balance follows the saved one and is hidden while the flag is off`() = runTest {
        val vm = viewModel()
        balance.value = AppResult.Success(CreditBalance(70, false))
        runCurrent()
        assertEquals(70, vm.uiState.value.balance)

        creditFlag.value = AppResult.Success(false)
        runCurrent()

        assertEquals(null, vm.uiState.value.balance)
    }

    @Test
    fun `a failed load shows the error, reload asks again`() = runTest {
        val vm = viewModel()
        loads.last().complete(AppResult.Failure(AppError.NoConnection))
        runCurrent()
        assertEquals(QuizContent.Error(AppError.NoConnection), vm.content)

        act(vm, QuizUiAction.Reload)
        assertEquals(QuizContent.Loading, vm.content)
        loaded(batch(1))

        assertTrue(vm.content is QuizContent.Question)
    }

    @Test
    fun `two options tapped quickly send one answer`() = runTest {
        val vm = viewModel()
        loaded(batch(1))

        vm.onAction(QuizUiAction.Choose(1))
        vm.onAction(QuizUiAction.Choose(2))
        runCurrent()
        act(vm, QuizUiAction.Choose(3))
        act(vm, QuizUiAction.RetrySend)
        act(vm, QuizUiAction.Next)

        assertEquals(listOf(1L to 1), sent)
        assertEquals(AnswerState.Sending(1), vm.question.answer)
    }

    @Test
    fun `a finished quiz reveals the answer with the counters of the server, next shows the next one`() = runTest {
        val vm = viewModel()
        loaded(batch(1, 2))
        act(vm, QuizUiAction.Choose(2))

        answered(finished(daily = daily(used = 1)))
        assertEquals(AnswerState.Revealed(2, true, 2, finished().pokemon, 10), vm.question.answer)
        assertEquals(daily(used = 1), vm.question.daily)
        act(vm, QuizUiAction.Choose(3))
        act(vm, QuizUiAction.Next)

        assertEquals(QuizContent.Question(quiz(2), daily(used = 1)), vm.content)
        assertEquals(1, sent.size)
    }

    @Test
    fun `wrong with a try left locks the option and lets the user choose again`() = runTest {
        val vm = viewModel()
        loaded(batch(1))
        act(vm, QuizUiAction.Choose(1))

        answered(AnswerOutcome.Retry(attemptsLeft = 1, creditBalance = 20, daily = daily(used = 1)))

        assertEquals(setOf(1), vm.question.quiz.wrongOptionIds)
        assertEquals(1, vm.question.quiz.attemptsLeft)
        assertEquals(AnswerState.Choosing, vm.question.answer)
        act(vm, QuizUiAction.Choose(1))
        act(vm, QuizUiAction.Choose(3))
        assertEquals(listOf(1L to 1, 1L to 3), sent)
    }

    @Test
    fun `a quiz already tried keeps its options locked`() = runTest {
        val vm = viewModel()
        loaded(QuizBatch(listOf(quiz(1, attemptsLeft = 1, wrong = setOf(4))), daily(), null))

        act(vm, QuizUiAction.Choose(4))

        assertEquals(emptyList<Pair<Long, Int>>(), sent)
    }

    @Test
    fun `after a send error only the same option can be sent again`() = runTest {
        val vm = viewModel()
        loaded(batch(1))
        act(vm, QuizUiAction.Choose(1))
        failed()
        assertEquals(AnswerState.SendFailed(1, AppError.NoConnection), vm.question.answer)

        act(vm, QuizUiAction.Choose(2))
        assertEquals(1, sent.size)
        act(vm, QuizUiAction.RetrySend)
        act(vm, QuizUiAction.RetrySend)
        assertEquals(AnswerState.Sending(1), vm.question.answer)
        failed(AppError.Server(503, null))
        act(vm, QuizUiAction.RetrySend)
        // Recorded the first time: the server gives the same result again.
        answered(finished(correct = false))

        assertEquals(listOf(1L to 1, 1L to 1, 1L to 1), sent)
        assertEquals(false, (vm.question.answer as AnswerState.Revealed).isCorrect)
    }

    @Test
    fun `an unavailable quiz is dropped`() = runTest {
        val vm = viewModel()
        loaded(batch(1, 2))
        act(vm, QuizUiAction.Choose(1))

        answered(AnswerOutcome.Unavailable)

        assertEquals(2L, vm.question.quiz.id)
        assertEquals(AnswerState.Choosing, vm.question.answer)
    }

    @Test
    fun `after the last of ten quizzes the next batch is loaded`() = runTest {
        val vm = viewModel()
        loaded(batch(*LongArray(10) { it + 1L }))

        repeat(10) { index ->
            assertEquals(index + 1L, vm.question.quiz.id)
            act(vm, QuizUiAction.Choose(2))
            answered(finished())
            assertEquals(1, loads.size)
            act(vm, QuizUiAction.Next)
        }

        assertEquals(2, loads.size)
        assertEquals(QuizContent.Loading, vm.content)
        loaded(batch(11))
        assertEquals(11L, vm.question.quiz.id)
    }

    @Test
    fun `no quiz left, and the counters when the server gives no reason`() = runTest {
        val vm = viewModel()
        loaded(batch(reason = QuizEmptyReason.NO_QUIZ))
        assertEquals(QuizContent.NoQuiz, vm.content)

        val other = viewModel()
        loaded(batch(daily = daily(used = 10, resetsAt = 60_000)))
        assertTrue(other.content is QuizContent.DailyLimit)
    }

    @Test
    fun `the countdown reloads at 0`() = runTest {
        val vm = viewModel()
        loaded(batch(daily = daily(used = 10, resetsAt = 3_000), reason = QuizEmptyReason.DAILY_LIMIT))
        assertEquals(QuizContent.DailyLimit(3), vm.content)
        act(vm, QuizUiAction.Reload) // not before 0
        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(QuizContent.DailyLimit(1), vm.content)
        assertEquals(1, loads.size)

        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(2, loads.size)
        assertEquals(QuizContent.DailyLimit(0), vm.content) // stays up while loading
        loaded(batch(1))
        assertTrue(vm.content is QuizContent.Question)
    }

    @Test
    fun `a server still at the limit is asked once for a reset time, then only by the button`() = runTest {
        val vm = viewModel()
        val limit = batch(daily = daily(used = 10, resetsAt = 1_000), reason = QuizEmptyReason.DAILY_LIMIT)
        loaded(limit)
        advanceUntilIdle()
        assertEquals(2, loads.size)

        loaded(limit)
        advanceUntilIdle()

        assertEquals(2, loads.size)
        assertEquals(QuizContent.DailyLimit(0), vm.content)
        act(vm, QuizUiAction.Reload)
        assertEquals(3, loads.size)
    }

    @Test
    fun `the daily limit answered to a send counts down to its resetsAt`() = runTest {
        val vm = viewModel()
        loaded(batch(1, 2))
        act(vm, QuizUiAction.Choose(1))

        answered(AnswerOutcome.DailyLimit(5_000))

        assertEquals(QuizContent.DailyLimit(5), vm.content)
        advanceTimeBy(5_001)
        assertEquals(2, loads.size)
    }

    @Test
    fun `the daily limit without resetsAt asks the server`() = runTest {
        val vm = viewModel()
        loaded(batch(1))
        act(vm, QuizUiAction.Choose(1))

        answered(AnswerOutcome.DailyLimit(null))

        assertEquals(2, loads.size)
        assertEquals(QuizContent.Loading, vm.content)
    }

    @Test
    fun `view Pokemon opens Details once and leaves the quiz as it is`() = runTest {
        val vm = viewModel()
        loaded(batch(1))
        act(vm, QuizUiAction.ViewPokemon) // no answer yet
        act(vm, QuizUiAction.Choose(2))
        answered(finished())
        val before = vm.content

        vm.onAction(QuizUiAction.ViewPokemon)
        vm.onAction(QuizUiAction.ViewPokemon)
        runCurrent()

        assertEquals(listOf<NavRequest>(NavRequest.Push(DetailsNavKey(25))), navigator.requests)
        assertEquals(before, vm.content)
        navigator.goBack()
        act(vm, QuizUiAction.ViewPokemon)
        assertEquals(2, navigator.requests.size)
    }

    @Test
    fun `back leaves only while on top`() = runTest {
        val vm = viewModel()

        act(vm, QuizUiAction.Back)
        act(vm, QuizUiAction.Back)

        assertEquals(listOf(ExploreNavKey), navigator.backStack)
        assertEquals(1, navigator.backCount)
    }

    @Test
    fun `losing the session goes to Login and drops the answer on its way`() = runTest {
        val vm = viewModel()
        loaded(batch(1))
        act(vm, QuizUiAction.Choose(1))

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()
        answered(finished())

        assertEquals(
            listOf<NavRequest>(NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(QuizNavKey)))),
            navigator.requests,
        )
        assertEquals(AnswerState.Sending(1), vm.question.answer)
    }

    @Test
    fun `a session lost under Details is acted on when the quiz is back on top, unless the user signed in again`() =
        runTest {
            viewModel()
            loaded(batch(1))
            fun show(change: () -> Unit) {
                change()
                Snapshot.sendApplyNotifications()
                runCurrent()
            }
            show { navigator.execute(NavRequest.Push(DetailsNavKey(25))) }

            show { auth.state.value = AppResult.Success(AuthState.LoggedOut) }
            assertEquals(DetailsNavKey(25), navigator.backStack.last())
            show { auth.signIn("u1") }
            show { navigator.goBack() }
            assertEquals(QuizNavKey, navigator.backStack.last())

            show { navigator.execute(NavRequest.Push(DetailsNavKey(25))) }
            show { auth.state.value = AppResult.Success(AuthState.LoggedOut) }
            show { navigator.goBack() }
            assertEquals(LoginNavKey(pending = NavRequest.Push(QuizNavKey)), navigator.backStack.last())
        }

    @Test
    fun `another user does not get the quiz of the first one`() = runTest {
        viewModel()
        loaded(batch(1))

        auth.signIn("u2")
        runCurrent()

        assertTrue(navigator.backStack.last() is LoginNavKey)
    }
}
