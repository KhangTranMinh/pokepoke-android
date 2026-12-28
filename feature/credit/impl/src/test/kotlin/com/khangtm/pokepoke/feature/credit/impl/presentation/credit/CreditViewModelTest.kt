package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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

    private fun viewModel() = CreditViewModel(
        observeCreditBalance = ObserveCreditBalanceUseCase { balance },
        refreshCredit = RefreshCreditUseCase {
            refreshCount++
            AppResult.Success(Unit)
        },
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = { feature ->
            require(feature == AppFeature.CREDIT_BALANCE) { "$feature is not asked for" }
            creditFlag.map { AppResult.Success(it) }
        },
        navigator = navigator,
    )

    @Test
    fun `asks for the balance once and follows it`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(CreditUiState(showsHistory = true), vm.uiState.value)

        balance.value = AppResult.Success(CreditBalance(20, false))
        advanceUntilIdle()
        balance.value = AppResult.Success(CreditBalance(120, false))
        advanceUntilIdle()

        assertEquals(CreditUiState(CreditBalance(120, false), showsHistory = true), vm.uiState.value)
        assertEquals(1, refreshCount)
    }

    @Test
    fun `an unreadable balance keeps what is shown`() = runTest {
        balance.value = AppResult.Success(CreditBalance(20, false))
        val vm = viewModel()
        advanceUntilIdle()
        balance.value = AppResult.Failure(AppError.Unknown())
        advanceUntilIdle()

        assertEquals(CreditBalance(20, false), vm.uiState.value.balance)
    }

    @Test
    fun `with the flag off there is no balance and no history row, and nothing is asked`() = runTest {
        creditFlag.value = false
        balance.value = AppResult.Success(CreditBalance(20, false))
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(CreditUiState(), vm.uiState.value)
        assertEquals(0, refreshCount)

        creditFlag.value = true
        advanceUntilIdle()
        assertEquals(CreditUiState(CreditBalance(20, false), showsHistory = true), vm.uiState.value)

        creditFlag.value = false
        advanceUntilIdle()
        assertEquals(CreditUiState(), vm.uiState.value)
    }

    @Test
    fun `the row opens the history, back goes back and signing out returns to the Me tab`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(CreditUiAction.OpenHistory)
        assertEquals(NavRequest.Push(CreditHistoryNavKey), navigator.requests.last())
        vm.onAction(CreditUiAction.Back)
        assertEquals(1, navigator.backCount)

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        advanceUntilIdle()

        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey)), navigator.requests.last())
    }
}
