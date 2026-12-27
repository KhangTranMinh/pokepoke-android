package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditTopUp
import com.khangtm.pokepoke.feature.credit.impl.presentation.credit.CreditRoute
import com.khangtm.pokepoke.feature.credit.impl.presentation.history.CreditHistoryRoute

internal fun creditEntryInstaller(topUp: CreditTopUp) = EntryProviderInstaller { scope ->
    scope.entry<CreditNavKey> { CreditRoute(topUp) }
    scope.entry<CreditHistoryNavKey> { CreditHistoryRoute() }
}
