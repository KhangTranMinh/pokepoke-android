package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.impl.presentation.ShopRoute

internal val ShopEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<ShopNavKey> { ShopRoute() }
}
