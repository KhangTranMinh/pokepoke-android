package com.khangtm.pokepoke.feature.payment.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.SubscriptionRoute
import com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.TransactionsRoute

internal val PaymentEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<SubscriptionNavKey> { SubscriptionRoute() }
    scope.entry<TransactionsNavKey> { TransactionsRoute() }
}
