package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


class ObserveFeatureEnabledUseCaseTest {

    private val repository = FakeFeatureFlagRepository()
    private val observe = ObserveFeatureEnabledUseCaseImpl(repository)

    private suspend fun enabled() = observe(AppFeature.QUIZ).first()

    @Test
    fun `nothing saved means off`() = runTest {
        AppFeature.entries.forEach { assertEquals(AppResult.Success(false), observe(it).first()) }
    }

    @Test
    fun `emits the saved value at once, then every change`() = runTest {
        repository.saved.value = mapOf(AppFeature.QUIZ to true)

        observe(AppFeature.QUIZ).test {
            assertEquals(AppResult.Success(true), awaitItem())
            repository.saved.value = mapOf(AppFeature.QUIZ to false)
            assertEquals(AppResult.Success(false), awaitItem())
        }
    }

    @Test
    fun `a forced value wins over the saved one, in both directions`() = runTest {
        repository.forced.value = mapOf(AppFeature.QUIZ to true)
        assertEquals(AppResult.Success(true), enabled())

        repository.saved.value = mapOf(AppFeature.QUIZ to true)
        repository.forced.value = mapOf(AppFeature.QUIZ to false)
        assertEquals(AppResult.Success(false), enabled())
    }

    @Test
    fun `a read error means off`() = runTest {
        repository.readError = DataResult.Failure(DataError.Local.Read(IllegalStateException("disk")))

        assertEquals(AppResult.Success(false), enabled())
    }

    private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.first(): T {
        var value: T? = null
        test {
            value = awaitItem()
            cancelAndIgnoreRemainingEvents()
        }
        return checkNotNull(value)
    }
}
