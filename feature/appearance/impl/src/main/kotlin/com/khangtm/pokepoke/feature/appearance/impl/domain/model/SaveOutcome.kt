package com.khangtm.pokepoke.feature.appearance.impl.domain.model

import com.khangtm.pokepoke.feature.payment.api.PlanTier

internal sealed interface SaveOutcome {
    data object Saved : SaveOutcome

    /** The plan does not cover the change and nothing was saved; [requiredPlan] null = not said. */
    data class PlanRequired(val requiredPlan: PlanTier?) : SaveOutcome
}
