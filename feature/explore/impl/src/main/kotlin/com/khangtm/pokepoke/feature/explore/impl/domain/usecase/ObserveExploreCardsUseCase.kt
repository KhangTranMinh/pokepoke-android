package com.khangtm.pokepoke.feature.explore.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** The cards to show, in order: those whose target is behind no flag, or behind a flag that is on. */
internal fun interface ObserveExploreCardsUseCase {
    operator fun invoke(): Flow<AppResult<List<ExploreCard>>>
}

internal class ObserveExploreCardsUseCaseImpl @Inject constructor(
    private val cards: Set<@JvmSuppressWildcards ExploreCard>,
    private val observeFeatureEnabled: ObserveFeatureEnabledUseCase,
) : ObserveExploreCardsUseCase {

    override fun invoke(): Flow<AppResult<List<ExploreCard>>> {
        val sorted = cards.sortedWith(compareBy<ExploreCard> { it.order }.thenBy { it.id })
        // `combine` of no flow never emits.
        if (sorted.isEmpty()) return flowOf(AppResult.Success(emptyList()))
        return combine(sorted.map(::observeVisible)) { visible ->
            sorted.filterIndexed { index, _ -> visible[index] }
        }.distinctUntilChanged().map { AppResult.Success(it) }
    }

    /** An unreadable flag counts as off. */
    private fun observeVisible(card: ExploreCard): Flow<Boolean> {
        val feature = (card.target as? FeatureGated)?.feature ?: return flowOf(true)
        return observeFeatureEnabled(feature).map { (it as? AppResult.Success)?.value == true }
    }
}
