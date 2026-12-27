package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.ui.translation.R

/** A null [planId] is a plan this version does not know. */
@Composable
internal fun planName(planId: PlanId?): String = stringResource(
    when (planId) {
        PlanId.MONTHLY -> R.string.payment_plan_monthly
        PlanId.YEARLY -> R.string.payment_plan_yearly
        null -> R.string.payment_plan_other
    },
)
