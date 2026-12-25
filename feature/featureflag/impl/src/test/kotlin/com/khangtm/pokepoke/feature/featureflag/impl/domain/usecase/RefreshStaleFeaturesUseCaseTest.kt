package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.featureflag.impl.domain.model.FeatureRefresh
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


class RefreshStaleFeaturesUseCaseTest {

    private val repository = FakeFeatureFlagRepository()
    private val auth = FakeAuthSession()
    private var now = 1_000_000L
    private val refreshStale = RefreshStaleFeaturesUseCaseImpl(repository, auth.observeAuthState, Clock { now })

    @Test
    fun `loads when nothing was loaded yet`() = runTest {
        refreshStale()

        assertEquals(listOf<String?>(null), repository.refreshedFor)
    }

    @Test
    fun `does not load again within 5 minutes`() = runTest {
        repository.lastRefresh = FeatureRefresh(null, now)
        now += FEATURE_MAX_AGE_MILLIS - 1

        refreshStale()

        assertEquals(emptyList<String?>(), repository.refreshedFor)
    }

    @Test
    fun `loads again from 5 minutes on`() = runTest {
        repository.lastRefresh = FeatureRefresh(null, now)
        now += FEATURE_MAX_AGE_MILLIS

        refreshStale()

        assertEquals(listOf<String?>(null), repository.refreshedFor)
    }

    @Test
    fun `loads when the last load was for another user`() = runTest {
        repository.lastRefresh = FeatureRefresh(null, now)
        auth.state.value = AppResult.Success(loggedIn("u1"))

        refreshStale()

        assertEquals(listOf<String?>("u1"), repository.refreshedFor)
    }
}
