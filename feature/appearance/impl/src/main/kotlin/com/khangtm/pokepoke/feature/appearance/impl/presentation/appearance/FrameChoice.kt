package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import com.khangtm.pokepoke.feature.shop.api.PlanTier

internal data class FrameChoice(
    /** Null = no frame. */
    val id: String?,
    val requiredPlan: PlanTier?,
    /** What is drawn now. */
    val isCurrent: Boolean,
    /** Picked before, but not covered by the plan now. */
    val isWaiting: Boolean,
    val isLocked: Boolean,
)
