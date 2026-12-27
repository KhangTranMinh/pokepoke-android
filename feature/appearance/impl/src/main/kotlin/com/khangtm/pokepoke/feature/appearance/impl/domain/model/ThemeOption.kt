package com.khangtm.pokepoke.feature.appearance.impl.domain.model

import com.khangtm.pokepoke.feature.payment.api.PlanTier

/** A theme the server offers; a null [requiredPlan] is a plan this version does not know. */
internal data class ThemeOption(val id: String, val requiredPlan: PlanTier?)
