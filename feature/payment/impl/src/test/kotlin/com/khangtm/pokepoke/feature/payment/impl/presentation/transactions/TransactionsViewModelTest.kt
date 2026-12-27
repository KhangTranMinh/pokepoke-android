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

    private fun TransactionsViewModel.items() = uiState.value.content as TransactionsContent.Items
    private fun TransactionsViewModel.ids() = items().transactions.map { it.id }

    @Test
    fun `pages are added until the last one, without a line twice`() = test {
        api.page(null, "a", "b", next = "c2")
        api.page("c2", "b", "c")

        val viewModel = open()
        assertEquals(LoadMoreState.Idle, viewModel.items().loadMore)
        send(viewModel, TransactionsUiAction.ReachEnd)
        send(viewModel, TransactionsUiAction.ReachEnd)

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
        send(viewModel, TransactionsUiAction.ReachEnd)
        assertEquals(LoadMoreState.Error(AppError.NoConnection), viewModel.items().loadMore)
        assertEquals(listOf("a"), viewModel.ids())
        send(viewModel, TransactionsUiAction.ReachEnd)
        assertEquals(2, api.calls.size)

        api.failWith = null
        send(viewModel, TransactionsUiAction.RetryLoadMore)

        assertEquals(listOf("a", "b"), viewModel.ids())
    }

    @Test
    fun `a first page that failed can be asked again`() = test {
        api.failWith = IOException()
        val viewModel = open()
        assertEquals(TransactionsContent.Error(AppError.NoConnection), viewModel.uiState.value.content)

        api.failWith = null
        send(viewModel, TransactionsUiAction.Retry)

        assertEquals(TransactionsContent.Empty, viewModel.uiState.value.content)
    }

    @Test
    fun `refreshing replaces the lines and starts the pages over`() = test {
        api.page(null, "a", next = "c2")
        api.page("c2", "b")
        val viewModel = open()
        send(viewModel, TransactionsUiAction.ReachEnd)

        api.page(null, "new", "a", next = "c2")
        send(viewModel, TransactionsUiAction.Refresh)

        assertEquals(listOf("new", "a"), viewModel.ids())
        assertEquals(LoadMoreState.Idle, viewModel.items().loadMore)
    }

    @Test
    fun `a refresh that failed keeps the lines and says so`() = test {
        api.page(null, "a")
        val viewModel = open()

        api.failWith = IOException()
        send(viewModel, TransactionsUiAction.Refresh)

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
        send(viewModel, TransactionsUiAction.ReachEnd)

        api.gate = null
        api.page(null, "new", next = "c2")
        send(viewModel, TransactionsUiAction.Refresh)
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

        assertEquals(TransactionsContent.Loading, viewModel.uiState.value.content)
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

        assertTrue(viewModel.uiState.value.content is TransactionsContent.Loading)
    }
}
