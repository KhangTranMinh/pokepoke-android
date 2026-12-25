package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsUseCasesTest {

    private data class Key(val id: Int) : NavKey
    private data object Unknown : NavKey

    private val fixture = AnalyticsFixture()

    @Test
    fun `the 20th queued event starts a send`() = runTest {
        val track = TrackEventUseCaseImpl(fixture.recorder, fixture.sendUseCase(), this, StandardTestDispatcher(testScheduler))

        repeat(18) { track(AnalyticsEvent("screen_viewed")) }
        advanceUntilIdle()
        assertTrue(fixture.events.sends.isEmpty())

        track(AnalyticsEvent("screen_viewed")) // 19 + app_opened
        advanceUntilIdle()
        assertEquals(listOf(20), fixture.events.sends.map { it.first.size })
    }

    @Test
    fun `a screen is recorded with the name of its mapper, an unknown key is not`() = runTest {
        val tracked = mutableListOf<AnalyticsEvent>()
        val trackScreen = TrackScreenUseCaseImpl(
            setOf(
                ScreenNameMapper { key -> (key as? Key)?.let { ScreenView("details", it.id) } },
                ScreenNameMapper { null },
            ),
        ) {
            tracked += it
            AppResult.Success(Unit)
        }

        trackScreen(Key(25))
        trackScreen(Unknown)

        assertEquals(
            listOf(AnalyticsEvent("screen_viewed", mapOf("screen" to "details", "pokemonId" to "25"))),
            tracked,
        )
    }

    @Test
    fun `the switch is observed and set`() = runTest {
        val observe = ObserveTrackingEnabledUseCaseImpl(fixture.sharing)
        val set = SetTrackingEnabledUseCaseImpl(fixture.recorder)

        assertEquals(AppResult.Success(true), observe().first())
        set(false)
        assertEquals(AppResult.Success(false), observe().first())
    }
}
