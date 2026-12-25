package com.khangtm.pokepoke.feature.explore.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.explore.impl.presentation.explore.ExploreRoute

internal val ExploreEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<ExploreNavKey> { ExploreRoute() }
}
