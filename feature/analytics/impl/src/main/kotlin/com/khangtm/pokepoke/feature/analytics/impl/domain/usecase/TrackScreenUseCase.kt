package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import javax.inject.Inject

internal const val EVENT_SCREEN_VIEWED = "screen_viewed"

/** Records `screen_viewed` for the screen of [NavKey]; a key no [ScreenNameMapper] knows is not recorded. */
internal fun interface TrackScreenUseCase {
    suspend operator fun invoke(key: NavKey): AppResult<Unit>
}

internal class TrackScreenUseCaseImpl @Inject constructor(
    private val mappers: @JvmSuppressWildcards Set<ScreenNameMapper>,
    private val trackEvent: TrackEventUseCase,
) : TrackScreenUseCase {

    override suspend fun invoke(key: NavKey): AppResult<Unit> {
        val view = mappers.firstNotNullOfOrNull { it.map(key) } ?: return AppResult.Success(Unit)
        val properties = buildMap {
            put("screen", view.screen)
            view.pokemonId?.let { put("pokemonId", it.toString()) }
        }
        return trackEvent(AnalyticsEvent(EVENT_SCREEN_VIEWED, properties))
    }
}
