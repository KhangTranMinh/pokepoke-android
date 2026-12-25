package com.khangtm.pokepoke.feature.explore.impl

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Stand-ins for the screens of T41 / T46. */
internal data object FakeQuizKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
    override val feature = AppFeature.QUIZ
}

internal data object FakeRewardsKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
    override val feature = AppFeature.REWARDS
}

internal data object UngatedKey : NavKey

internal fun fakeCard(id: String, order: Int, target: NavKey) = ExploreCard(
    id = id,
    order = order,
    title = R.string.home_tab,
    description = R.string.favourite_tab,
    actionLabel = R.string.profile_tab,
    illustration = com.khangtm.pokepoke.ui.designsystem.R.drawable.ic_catching_pokemon,
    target = target,
)

internal val quizCard = fakeCard("quiz", 100, FakeQuizKey)
internal val rewardsCard = fakeCard("rewards", 200, FakeRewardsKey)

internal class FakeFlags(vararg enabled: AppFeature) {
    val enabled = MutableStateFlow(enabled.toSet())

    val observe = ObserveFeatureEnabledUseCase { feature -> this.enabled.map { AppResult.Success(feature in it) } }
}
