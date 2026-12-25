package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveCreditBalanceUseCaseTest {

    private val auth = FakeAuthSession()
    private val repository = FakeCreditRepository()
    private val observe = ObserveCreditBalanceUseCaseImpl(repository, auth.observeAuthState)

    @Test
    fun `follows the signed-in user and is null when signed out or on an unreadable session`() = runTest {
        repository.balances.value = mapOf("u1" to CreditBalance(20, false), "u2" to CreditBalance(5, true))
        val seen = mutableListOf<AppResult<CreditBalance?>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { observe().toList(seen) }

        auth.state.value = loggedIn("u1")
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        auth.state.value = loggedIn("u2")
        auth.state.value = AppResult.Failure(AppError.Unknown())

        assertEquals(
            listOf(null, CreditBalance(20, false), null, CreditBalance(5, true), null).map { AppResult.Success(it) },
            seen,
        )
    }
}
