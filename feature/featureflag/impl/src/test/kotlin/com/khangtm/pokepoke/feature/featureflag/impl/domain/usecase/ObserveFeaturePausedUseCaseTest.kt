package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


class ObserveFeaturePausedUseCaseTest {

    private val repository = FakeFeatureFlagRepository()
    private val observe = ObserveFeaturePausedUseCaseImpl(repository)

    @Test
    fun `the notice is pending from the report until it is consumed`() = runTest {
        assertEquals(AppResult.Success(false), observe().first())

        ReportFeaturePausedUseCaseImpl(repository)()
        assertEquals(AppResult.Success(true), observe().first())

        ConsumeFeaturePausedUseCaseImpl(repository)()
        assertEquals(AppResult.Success(false), observe().first())
    }
}
