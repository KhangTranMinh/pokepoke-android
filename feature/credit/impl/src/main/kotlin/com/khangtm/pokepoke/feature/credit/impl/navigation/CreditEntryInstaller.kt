package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditTopUp
import com.khangtm.pokepoke.feature.credit.impl.presentation.CreditRoute

internal fun creditEntryInstaller(topUp: CreditTopUp) = EntryProviderInstaller { scope ->
    scope.entry<CreditNavKey> { CreditRoute(topUp) }
}
