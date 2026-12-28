package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey
import com.khangtm.pokepoke.feature.payment.impl.FakeTransactionApi
import com.khangtm.pokepoke.feature.payment.impl.data.repository.TransactionRepositoryImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetTransactionsUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.signedIn
import com.khangtm.pokepoke.ui.common.LoadMoreState
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val api = FakeTransactionApi()
    private val auth = FakeAuthSession().apply { state.value = signedIn("u1") }
    private val navigator = FakeNavigator(listOf(ProfileNavKey, TransactionsNavKey))

    private fun test(block: suspend TestScope.() -> Unit) = runTest(mainDispatcher.testDispatcher, testBody = block)

    private fun TestScope.open(): TransactionsViewModel {
        val repository = TransactionRepositoryImpl(api, HttpErrorCodeParser { null })
        val viewModel =
            TransactionsViewModel(GetTransactionsUseCaseImpl(repository), auth.observeAuthState, navigator)
        runCurrent()
        return viewModel
    }

    private fun TestScope.send(viewModel: TransactionsViewModel, action: TransactionsUiAction) {
        viewModel.onAction(action)
        runCurrent()
    }

    private fun TransactionsViewModel.items() = uiState.value.topUps.content as TransactionsContent.Items
    private fun TransactionsViewModel.ids() = items().transactions.map { it.id }

    @Test
    fun `pages are added until the last one, without a line twice`() = test {
        api.page(null, "a", "b", next = "c2")
        api.page("c2", "b", "c")

        val viewModel = open()
        assertEquals(LoadMoreState.Idle, viewModel.items().loadMore)
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.TOPUP))
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.TOPUP))

        assertEquals(listOf("a", "b", "c"), viewModel.ids())
        assertEquals(LoadMoreState.EndReached, viewModel.items().loadMore)
        assertEquals(listOf(null, "c2"), api.calls)
    }

    @Test
    fun `a later page that failed keeps the lines and only Retry asks again`() = test {
        api.page(null, "a", next = "c2")
        api.page("c2", "b")
        val viewModel = open()

        api.failWith = IOException()
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.TOPUP))
        assertEquals(LoadMoreState.Error(AppError.NoConnection), viewModel.items().loadMore)
        assertEquals(listOf("a"), viewModel.ids())
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.TOPUP))
        assertEquals(2, api.calls.size)

        api.failWith = null
        send(viewModel, TransactionsUiAction.RetryLoadMore(TransactionType.TOPUP))

        assertEquals(listOf("a", "b"), viewModel.ids())
    }

    @Test
    fun `a first page that failed can be asked again`() = test {
        api.failWith = IOException()
        val viewModel = open()
        assertEquals(TransactionsContent.Error(AppError.NoConnection), viewModel.uiState.value.topUps.content)

        api.failWith = null
        send(viewModel, TransactionsUiAction.Retry(TransactionType.TOPUP))

        assertEquals(TransactionsContent.Empty, viewModel.uiState.value.topUps.content)
    }

    @Test
    fun `refreshing replaces the lines and starts the pages over`() = test {
        api.page(null, "a", next = "c2")
        api.page("c2", "b")
        val viewModel = open()
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.TOPUP))

        api.page(null, "new", "a", next = "c2")
        send(viewModel, TransactionsUiAction.Refresh(TransactionType.TOPUP))

        assertEquals(listOf("new", "a"), viewModel.ids())
        assertEquals(LoadMoreState.Idle, viewModel.items().loadMore)
    }

    @Test
    fun `a refresh that failed keeps the lines and says so`() = test {
        api.page(null, "a")
        val viewModel = open()

        api.failWith = IOException()
        send(viewModel, TransactionsUiAction.Refresh(TransactionType.TOPUP))

        assertEquals(listOf("a"), viewModel.ids())
        assertNotNull(viewModel.uiState.value.message)
        send(viewModel, TransactionsUiAction.MessageShown)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `a page on its way when the list is refreshed is not added`() = test {
        api.page(null, "a", next = "c2")
        api.page("c2", "old")
        val viewModel = open()
        val gate = CompletableDeferred<Unit>()
        api.gate = gate
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.TOPUP))

        api.gate = null
        api.page(null, "new", next = "c2")
        send(viewModel, TransactionsUiAction.Refresh(TransactionType.TOPUP))
        gate.complete(Unit)
        runCurrent()

        assertEquals(listOf("new"), viewModel.ids())
        assertEquals(LoadMoreState.Idle, viewModel.items().loadMore)
    }

    @Test
    fun `signing out clears the lines and leaves the screen`() = test {
        api.page(null, "a")
        val viewModel = open()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()

        assertEquals(TransactionsContent.Loading, viewModel.uiState.value.topUps.content)
        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey)), navigator.requests.last())
    }

    @Test
    fun `an answer for the previous user is never shown`() = test {
        api.page(null, "of-u1")
        val gate = CompletableDeferred<Unit>()
        api.gate = gate
        val viewModel = open()

        auth.state.value = signedIn("u2")
        runCurrent()
        gate.complete(Unit)
        runCurrent()

        assertTrue(viewModel.uiState.value.topUps.content is TransactionsContent.Loading)
    }

    @Test
    fun `a tab loads when it is first shown and keeps its own lines and cursor`() = test {
        api.page(null, "a", next = "c2")
        val viewModel = open()
        assertEquals(listOf("topup"), api.types)

        api.page(null, "plan", next = "p2")
        api.page("p2", "plan-2")
        send(viewModel, TransactionsUiAction.Select(TransactionType.SUBSCRIPTION))
        send(viewModel, TransactionsUiAction.ReachEnd(TransactionType.SUBSCRIPTION))

        assertEquals(listOf("topup", "subscription", "subscription"), api.types)
        assertEquals(listOf(null, null, "p2"), api.calls)
        val plans = viewModel.uiState.value.plans.content as TransactionsContent.Items
        assertEquals(listOf("plan", "plan-2"), plans.transactions.map { it.id })
        assertEquals(listOf("a"), viewModel.ids())

        send(viewModel, TransactionsUiAction.Select(TransactionType.TOPUP))
        send(viewModel, TransactionsUiAction.Select(TransactionType.SUBSCRIPTION))
        assertEquals(3, api.calls.size)
    }

    @Test
    fun `one tab failing or refreshing leaves the other as it is`() = test {
        api.page(null, "a")
        val viewModel = open()

        api.failWith = IOException()
        send(viewModel, TransactionsUiAction.Select(TransactionType.SUBSCRIPTION))

        assertEquals(TransactionsContent.Error(AppError.NoConnection), viewModel.uiState.value.plans.content)
        assertEquals(listOf("a"), viewModel.ids())

        api.failWith = null
        send(viewModel, TransactionsUiAction.Retry(TransactionType.SUBSCRIPTION))
        assertEquals(listOf("a"), viewModel.ids())
        assertTrue(viewModel.uiState.value.plans.content is TransactionsContent.Items)
    }
}
