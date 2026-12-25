package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.credit.impl.presentation.CreditHistoryRoute

internal val CreditEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<CreditHistoryNavKey> { CreditHistoryRoute() }
}
