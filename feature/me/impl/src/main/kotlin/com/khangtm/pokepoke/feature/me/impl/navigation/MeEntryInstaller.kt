package com.khangtm.pokepoke.feature.me.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.feature.me.api.SessionsNavKey
import com.khangtm.pokepoke.feature.me.impl.presentation.me.MeRoute
import com.khangtm.pokepoke.feature.me.impl.presentation.sessions.SessionsRoute

internal val MeEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<MeNavKey> { MeRoute() }
    scope.entry<SessionsNavKey> { SessionsRoute() }
}
