package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards.RewardsRoute
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionPageFactory
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionRoute

internal fun crossPlatformEntryInstaller(collectionPages: CollectionPageFactory, showBadge: Boolean) =
    EntryProviderInstaller { scope ->
        scope.entry<RewardsNavKey> { key -> RewardsRoute(key, showBadge) }
        scope.entry<CollectionNavKey> { CollectionRoute(collectionPages, showBadge) }
    }
