package com.khangtm.pokepoke.feature.payment.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.RequiresAuth

/**
 * The transaction history, pushed from the Me tab and the subscription screen. Needs a signed-in user. No flag gates it:
 * the server never blocks reading it (backend `docs/api.md` §19.4), and it is reached from screens that are gated.
 */
data object TransactionsNavKey : NavKey, RequiresAuth, FullScreen
