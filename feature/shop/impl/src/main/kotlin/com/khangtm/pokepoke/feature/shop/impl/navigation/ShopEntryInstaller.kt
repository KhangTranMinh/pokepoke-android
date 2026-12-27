package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.shop.impl.presentation.shop.ShopRoute
import com.khangtm.pokepoke.feature.shop.impl.presentation.subscription.SubscriptionRoute

internal val ShopEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<ShopNavKey> { ShopRoute() }
    scope.entry<SubscriptionNavKey> { SubscriptionRoute() }
}
