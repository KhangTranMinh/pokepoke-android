package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


class RefreshFeaturesUseCaseTest {

    private val repository = FakeFeatureFlagRepository()
    private val auth = FakeAuthSession()
    private val refresh = RefreshFeaturesUseCaseImpl(repository, auth.observeAuthState)

    @Test
    fun `loads for the current user, so sign in and sign out load again`() = runTest {
        refresh()
        auth.state.value = AppResult.Success(loggedIn("u1"))
        refresh()
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        refresh()

        assertEquals(listOf(null, "u1", null), repository.refreshedFor)
    }

    @Test
    fun `a failed load is returned`() = runTest {
        repository.onRefresh = { DataResult.Failure(DataError.Network.NoConnection) }

        assertEquals(true, refresh() is AppResult.Failure)
    }
}
