package com.khangtm.pokepoke.feature.credit.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.GetCreditEntriesUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.ui.common.LoadMoreState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreditViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val auth = FakeAuthSession().apply {
        state.value = AppResult.Success(AuthState.LoggedIn(Session("u1", "ash@example.com", "Ash", 0L)))
    }
    private val balance = MutableStateFlow<AppResult<CreditBalance?>>(AppResult.Success(null))
    private var refreshCount = 0
    private val creditFlag = MutableStateFlow(true)
    private val navigator = FakeNavigator(listOf(ProfileNavKey, CreditNavKey))

    /** Each page request waits for [answer]. */
    private val cursors = mutableListOf<String?>()
    private val pending = mutableListOf<CompletableDeferred<AppResult<CreditPage>>>()

    private fun viewModel() = CreditViewModel(
        observeCreditBalance = ObserveCreditBalanceUseCase { balance },
        refreshCredit = RefreshCreditUseCase {
            refreshCount++
            AppResult.Success(Unit)
        },
        getCreditEntries = GetCreditEntriesUseCase { cursor ->
            cursors += cursor
            CompletableDeferred<AppResult<CreditPage>>().also { pending += it }.await()
        },
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = { feature ->
            require(feature == AppFeature.CREDIT_BALANCE) { "$feature is not asked for" }
            creditFlag.map { AppResult.Success(it) }
        },
        navigator = navigator,
    )

    private fun answer(vararg ids: Long, next: String? = null) {
        pending.last().complete(AppResult.Success(CreditPage(ids.map(::entry), next)))
    }

    private fun fail() {
        pending.last().complete(AppResult.Failure(AppError.NoConnection))
    }

    private fun entry(id: Long) = CreditEntry(id, 1, 1, CreditReason.WELCOME, 0L)

    private fun items(vararg ids: Long, loadMore: LoadMoreState) =
        CreditHistoryContent.Items(ids.map(::entry), loadMore)

    @Test
    fun `loads the balance and the first page`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(CreditHistoryContent.Loading, vm.uiState.value.history)

        answer(2, 1)
        balance.value = AppResult.Success(CreditBalance(20, false))
        advanceUntilIdle()

        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
        assertEquals(CreditBalance(20, false), vm.uiState.value.balance)
        assertEquals(1, refreshCount)
        assertEquals(listOf<String?>(null), cursors)
    }

    @Test
    fun `no entries is the empty state`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer()
        advanceUntilIdle()

        assertEquals(CreditHistoryContent.Empty, vm.uiState.value.history)
    }

    @Test
    fun `an error is shown and Retry loads balance and page again`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        fail()
        advanceUntilIdle()
        assertEquals(CreditHistoryContent.Error(AppError.NoConnection), vm.uiState.value.history)

        vm.onAction(CreditUiAction.Retry)
        vm.onAction(CreditUiAction.Retry)
        assertEquals(CreditHistoryContent.Loading, vm.uiState.value.history)
        advanceUntilIdle()
        answer(1)
        advanceUntilIdle()

        assertEquals(items(1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
        assertEquals(2, refreshCount)
        assertEquals(2, cursors.size)
    }

    @Test
    fun `the next page is asked once with the cursor and repeated rows are dropped`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer(3, 2, next = "c1")
        advanceUntilIdle()

        vm.onAction(CreditUiAction.ReachEnd)
        vm.onAction(CreditUiAction.ReachEnd)
        vm.onAction(CreditUiAction.RetryLoadMore)
        advanceUntilIdle()
        assertEquals(items(3, 2, loadMore = LoadMoreState.Loading), vm.uiState.value.history)
        answer(2, 1)
        advanceUntilIdle()

        assertEquals(items(3, 2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
        assertEquals(listOf(null, "c1"), cursors)

        vm.onAction(CreditUiAction.ReachEnd)
        advanceUntilIdle()
        assertEquals(2, cursors.size)
    }

    @Test
    fun `a failed next page waits for Retry and asks the same cursor`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer(2, next = "c1")
        advanceUntilIdle()
        vm.onAction(CreditUiAction.ReachEnd)
        advanceUntilIdle()
        fail()
        advanceUntilIdle()
        assertEquals(items(2, loadMore = LoadMoreState.Error(AppError.NoConnection)), vm.uiState.value.history)

        vm.onAction(CreditUiAction.ReachEnd)
        advanceUntilIdle()
        assertEquals(2, cursors.size)
        vm.onAction(CreditUiAction.RetryLoadMore)
        advanceUntilIdle()
        answer(1)
        advanceUntilIdle()

        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
        assertEquals(listOf(null, "c1", "c1"), cursors)
    }

    @Test
    fun `actions before the first page do nothing`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onAction(CreditUiAction.ReachEnd)
        vm.onAction(CreditUiAction.Retry)
        advanceUntilIdle()

        assertEquals(1, cursors.size)
    }

    @Test
    fun `an unreadable balance keeps what is shown`() = runTest {
        balance.value = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()
        advanceUntilIdle()

        assertNull(vm.uiState.value.balance)
    }

    @Test
    fun `with the flag off there is no balance and no history, and nothing is asked`() = runTest {
        creditFlag.value = false
        balance.value = AppResult.Success(CreditBalance(20, false))
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(CreditUiState(), vm.uiState.value)
        assertEquals(0, refreshCount)
        assertTrue(cursors.isEmpty())

        creditFlag.value = true
        advanceUntilIdle()
        answer(1)
        advanceUntilIdle()
        assertEquals(items(1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)

        creditFlag.value = false
        advanceUntilIdle()
        assertEquals(CreditUiState(), vm.uiState.value)
    }

    @Test
    fun `a new balance loads the history again, keeping it on screen meanwhile and on failure`() = runTest {
        balance.value = AppResult.Success(CreditBalance(20, false))
        val vm = viewModel()
        advanceUntilIdle()
        answer(1, next = "c1")
        advanceUntilIdle()

        // The same number again, stale or not, is not a change.
        balance.value = AppResult.Success(CreditBalance(20, true))
        advanceUntilIdle()
        assertEquals(1, cursors.size)

        // Paid: the balance is new.
        balance.value = AppResult.Success(CreditBalance(120, false))
        advanceUntilIdle()
        assertEquals(items(1, loadMore = LoadMoreState.Idle), vm.uiState.value.history)
        answer(2, 1)
        advanceUntilIdle()
        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
        assertEquals(listOf<String?>(null, null), cursors)

        balance.value = AppResult.Success(CreditBalance(119, false))
        advanceUntilIdle()
        fail()
        advanceUntilIdle()
        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
    }

    @Test
    fun `a next page on its way is dropped when the list is loaded again`() = runTest {
        balance.value = AppResult.Success(CreditBalance(20, false))
        val vm = viewModel()
        advanceUntilIdle()
        answer(2, next = "c1")
        advanceUntilIdle()
        vm.onAction(CreditUiAction.ReachEnd)
        advanceUntilIdle()
        val nextPage = pending.last()

        balance.value = AppResult.Success(CreditBalance(120, false))
        advanceUntilIdle()
        answer(3, 2)
        advanceUntilIdle()
        nextPage.complete(AppResult.Success(CreditPage(listOf(entry(1)), null)))
        advanceUntilIdle()

        assertEquals(items(3, 2, loadMore = LoadMoreState.EndReached), vm.uiState.value.history)
    }

    @Test
    fun `back goes back and signing out returns to the Me tab`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(CreditUiAction.Back)
        assertEquals(1, navigator.backCount)

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        advanceUntilIdle()

        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey)), navigator.requests.last())
    }
}
