package com.khangtm.pokepoke.feature.shop.impl.domain.model

/** What the server last said; a null [subscription] = the user never bought a plan. */
internal data class CurrentPlan(val subscription: Subscription?)
