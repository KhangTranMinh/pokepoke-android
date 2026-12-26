package com.khangtm.pokepoke.feature.chat.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey
import com.khangtm.pokepoke.feature.chat.impl.presentation.ChatRoute

internal val ChatEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<ChatNavKey> { ChatRoute() }
}
