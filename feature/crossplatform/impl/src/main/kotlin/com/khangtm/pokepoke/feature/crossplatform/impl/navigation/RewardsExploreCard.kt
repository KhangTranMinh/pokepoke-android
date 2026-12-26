package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.R
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.ui.translation.R as TranslationR

/** The reward shop in the Explore tab; hidden while the flag of [RewardsNavKey] is off. */
internal val RewardsExploreCard = ExploreCard(
    id = "rewards",
    order = 200,
    title = TranslationR.string.rewards_card_title,
    description = TranslationR.string.rewards_card_description,
    actionLabel = TranslationR.string.rewards_card_action,
    illustration = R.drawable.rewards_illustration,
    target = RewardsNavKey(),
)
