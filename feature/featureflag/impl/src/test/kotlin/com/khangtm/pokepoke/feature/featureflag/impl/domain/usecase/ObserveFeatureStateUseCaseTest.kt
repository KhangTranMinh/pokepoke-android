package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveFeatureStateUseCaseTest {

    private val repository = FakeFeatureFlagRepository()
    private val observe = ObserveFeatureStateUseCaseImpl(repository)

    private suspend fun state() = observe(AppFeature.EVENT_TRACKING).first()

    @Test
    fun `never loaded is null, not off`() = runTest {
        assertEquals(AppResult.Success(null), state())
    }

    @Test
    fun `saved and forced values, forced first`() = runTest {
        repository.saved.value = mapOf(AppFeature.EVENT_TRACKING to false)
        assertEquals(AppResult.Success(false), state())

        repository.forced.value = mapOf(AppFeature.EVENT_TRACKING to true)
        assertEquals(AppResult.Success(true), state())
    }

    @Test
    fun `a read error is null`() = runTest {
        repository.readError = DataResult.Failure(DataError.Local.Read(IllegalStateException("disk")))

        assertEquals(AppResult.Success(null), state())
    }
}
