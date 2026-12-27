package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import com.khangtm.pokepoke.feature.payment.api.PlanTier

/** A row of the frames or of the themes. */
internal data class AppearanceChoice(
    /** Null = no frame, or the default theme. */
    val id: String?,
    val requiredPlan: PlanTier?,
    /** What is drawn now. */
    val isCurrent: Boolean,
    /** Picked before, but not covered by the plan now. */
    val isWaiting: Boolean,
    val isLocked: Boolean,
)
