package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateCreditBalanceUseCaseTest {

    private val auth = FakeAuthSession()
    private val repository = FakeCreditRepository()
    private val update = UpdateCreditBalanceUseCaseImpl(repository, auth.observeAuthState)

    @Test
    fun `hands the number of the response to the repository for the signed-in user`() = runTest {
        auth.state.value = loggedIn("u1")

        assertEquals(AppResult.Success(Unit), update(42))

        assertEquals(listOf<Pair<String?, Int>>("u1" to 42), repository.updates)
    }
}
