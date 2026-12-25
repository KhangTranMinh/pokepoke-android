package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo.CrossPlatformDemoRoute

internal val CrossPlatformEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<CrossPlatformDemoNavKey> { CrossPlatformDemoRoute() }
}
