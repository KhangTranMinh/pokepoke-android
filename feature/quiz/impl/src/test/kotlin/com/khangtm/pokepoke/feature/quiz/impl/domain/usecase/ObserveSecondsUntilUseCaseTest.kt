package com.khangtm.pokepoke.feature.quiz.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveSecondsUntilUseCaseTest {

    @Test
    fun `counts the seconds rounded up down to 0, then completes`() = runTest {
        val values = ObserveSecondsUntilUseCaseImpl(Clock { currentTime })(2_500).toList()

        assertEquals(listOf(3L, 2L, 1L, 0L).map { AppResult.Success(it) }, values)
        assertEquals(2_500, currentTime)
    }

    @Test
    fun `a moment in the past is 0 at once`() = runTest {
        val values = ObserveSecondsUntilUseCaseImpl(Clock { 10_000 })(5_000).toList()

        assertEquals(listOf(AppResult.Success(0L)), values)
    }

    @Test
    fun `follows the clock after the device slept`() = runTest {
        var slept = 0L
        val values = mutableListOf<Long>()

        ObserveSecondsUntilUseCaseImpl(Clock { currentTime + slept })(60_000).collect {
            values += (it as AppResult.Success).value
            slept = 58_000
        }

        assertEquals(listOf(60L, 1L, 0L), values)
    }
}
