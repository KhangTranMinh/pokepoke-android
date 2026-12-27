package com.khangtm.pokepoke.feature.appearance.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceRoute

internal val AppearanceEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<AppearanceNavKey> { AppearanceRoute() }
}
