package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.R
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.ui.translation.R as TranslationR

/** The card collection in the Explore tab; hidden while the flag of [CollectionNavKey] is off. */
internal val CollectionExploreCard = ExploreCard(
    id = "collection",
    order = 300,
    title = TranslationR.string.collection_card_title,
    description = TranslationR.string.collection_card_description,
    actionLabel = TranslationR.string.collection_card_action,
    illustration = R.drawable.collection_illustration,
    target = CollectionNavKey,
)
