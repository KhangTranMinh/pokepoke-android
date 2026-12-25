package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshCreditUseCaseTest {

    private val auth = FakeAuthSession()
    private val repository = FakeCreditRepository()
    private val refresh = RefreshCreditUseCaseImpl(repository, auth.observeAuthState)

    @Test
    fun `refreshes for the signed-in user, or for nobody`() = runTest {
        refresh()
        auth.state.value = loggedIn("u1")
        refresh()

        assertEquals(listOf(null, "u1"), repository.refreshedFor)
    }

    @Test
    fun `a failure of the repository is returned`() = runTest {
        repository.result = DataResult.Failure(DataError.Network.NoConnection)

        assertEquals(AppResult.Failure(AppError.NoConnection), refresh())
    }
}
