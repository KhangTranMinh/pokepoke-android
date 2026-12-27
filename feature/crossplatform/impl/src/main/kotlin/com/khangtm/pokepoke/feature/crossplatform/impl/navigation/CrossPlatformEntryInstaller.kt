package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards.RewardsRoute
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionPageFactory
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionRoute
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo.CrossPlatformDemoRoute

internal fun crossPlatformEntryInstaller(collectionPages: CollectionPageFactory) = EntryProviderInstaller { scope ->
    scope.entry<CrossPlatformDemoNavKey> { CrossPlatformDemoRoute() }
    scope.entry<RewardsNavKey> { key -> RewardsRoute(key) }
    scope.entry<CollectionNavKey> { CollectionRoute(collectionPages) }
}
