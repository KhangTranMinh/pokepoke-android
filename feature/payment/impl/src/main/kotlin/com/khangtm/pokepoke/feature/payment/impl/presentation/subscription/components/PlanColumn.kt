package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanOffer

/** One plan as it is offered now. */
internal data class PlanColumn(
    val offer: PlanOffer,
    /** The plan the user has. */
    val isCurrent: Boolean,
    /** The plan the user changes to at the end of the period. */
    val isNext: Boolean,
    val isBuying: Boolean,
    val enabled: Boolean,
)
