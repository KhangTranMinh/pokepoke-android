package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.GetCreditEntriesUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.ui.common.LoadMoreState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreditHistoryViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val auth = FakeAuthSession().apply {
        state.value = AppResult.Success(AuthState.LoggedIn(Session("u1", "ash@example.com", "Ash", 0L)))
    }
    private val navigator = FakeNavigator(listOf(ProfileNavKey, CreditNavKey, CreditHistoryNavKey))

    /** Each page request waits for [answer]. */
    private val cursors = mutableListOf<String?>()
    private val pending = mutableListOf<CompletableDeferred<AppResult<CreditPage>>>()

    private fun viewModel() = CreditHistoryViewModel(
        getCreditEntries = GetCreditEntriesUseCase { cursor ->
            cursors += cursor
            CompletableDeferred<AppResult<CreditPage>>().also { pending += it }.await()
        },
        observeAuthState = auth.observeAuthState,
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
    fun `loads the first page`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(CreditHistoryContent.Loading, vm.uiState.value.content)

        answer(2, 1)
        advanceUntilIdle()

        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
        assertEquals(listOf<String?>(null), cursors)
    }

    @Test
    fun `no entries is the empty state`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer()
        advanceUntilIdle()

        assertEquals(CreditHistoryContent.Empty, vm.uiState.value.content)
    }

    @Test
    fun `an error is shown and Retry loads the page again`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        fail()
        advanceUntilIdle()
        assertEquals(CreditHistoryContent.Error(AppError.NoConnection), vm.uiState.value.content)

        vm.onAction(CreditHistoryUiAction.Retry)
        vm.onAction(CreditHistoryUiAction.Retry)
        assertEquals(CreditHistoryContent.Loading, vm.uiState.value.content)
        advanceUntilIdle()
        answer(1)
        advanceUntilIdle()

        assertEquals(items(1, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
        assertEquals(2, cursors.size)
    }

    @Test
    fun `the next page is asked once with the cursor and repeated rows are dropped`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer(3, 2, next = "c1")
        advanceUntilIdle()

        vm.onAction(CreditHistoryUiAction.ReachEnd)
        vm.onAction(CreditHistoryUiAction.ReachEnd)
        vm.onAction(CreditHistoryUiAction.RetryLoadMore)
        advanceUntilIdle()
        assertEquals(items(3, 2, loadMore = LoadMoreState.Loading), vm.uiState.value.content)
        answer(2, 1)
        advanceUntilIdle()

        assertEquals(items(3, 2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
        assertEquals(listOf(null, "c1"), cursors)

        vm.onAction(CreditHistoryUiAction.ReachEnd)
        advanceUntilIdle()
        assertEquals(2, cursors.size)
    }

    @Test
    fun `a failed next page waits for Retry and asks the same cursor`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer(2, next = "c1")
        advanceUntilIdle()
        vm.onAction(CreditHistoryUiAction.ReachEnd)
        advanceUntilIdle()
        fail()
        advanceUntilIdle()
        assertEquals(items(2, loadMore = LoadMoreState.Error(AppError.NoConnection)), vm.uiState.value.content)

        vm.onAction(CreditHistoryUiAction.ReachEnd)
        advanceUntilIdle()
        assertEquals(2, cursors.size)
        vm.onAction(CreditHistoryUiAction.RetryLoadMore)
        advanceUntilIdle()
        answer(1)
        advanceUntilIdle()

        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
        assertEquals(listOf(null, "c1", "c1"), cursors)
    }

    @Test
    fun `actions before the first page do nothing`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onAction(CreditHistoryUiAction.ReachEnd)
        vm.onAction(CreditHistoryUiAction.Retry)
        advanceUntilIdle()

        assertEquals(1, cursors.size)
    }

    @Test
    fun `pulling down replaces the list, and a failure keeps it and says so`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer(1, next = "c1")
        advanceUntilIdle()

        vm.onAction(CreditHistoryUiAction.Refresh)
        vm.onAction(CreditHistoryUiAction.Refresh)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isRefreshing)
        answer(2, 1)
        advanceUntilIdle()
        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
        assertEquals(listOf<String?>(null, null), cursors)

        vm.onAction(CreditHistoryUiAction.Refresh)
        advanceUntilIdle()
        fail()
        advanceUntilIdle()
        assertEquals(items(2, 1, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
        assertFalse(vm.uiState.value.isRefreshing)
        assertNotNull(vm.uiState.value.message)
        vm.onAction(CreditHistoryUiAction.MessageShown)
        assertNull(vm.uiState.value.message)
    }

    @Test
    fun `a next page on its way is dropped by a refresh`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        answer(2, next = "c1")
        advanceUntilIdle()
        vm.onAction(CreditHistoryUiAction.ReachEnd)
        advanceUntilIdle()
        val nextPage = pending.last()

        vm.onAction(CreditHistoryUiAction.Refresh)
        advanceUntilIdle()
        answer(3, 2)
        advanceUntilIdle()
        nextPage.complete(AppResult.Success(CreditPage(listOf(entry(1)), null)))
        advanceUntilIdle()

        assertEquals(items(3, 2, loadMore = LoadMoreState.EndReached), vm.uiState.value.content)
    }

    @Test
    fun `back goes back and signing out returns to the Me tab`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(CreditHistoryUiAction.Back)
        assertEquals(1, navigator.backCount)

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        advanceUntilIdle()

        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey)), navigator.requests.last())
    }
}
