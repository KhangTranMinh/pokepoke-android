package com.khangtm.pokepoke.feature.favourite.impl.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.favourite.api.FavouriteNavKey
import com.khangtm.pokepoke.feature.favourite.impl.presentation.favourite.FavouriteRoute
import com.khangtm.pokepoke.feature.favourite.impl.presentation.favourite.components.DetailPlaceholder

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal val FavouriteEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<FavouriteNavKey>(
        metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { DetailPlaceholder() }),
    ) { FavouriteRoute() }
}
