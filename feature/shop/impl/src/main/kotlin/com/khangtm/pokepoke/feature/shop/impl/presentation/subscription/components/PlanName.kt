package com.khangtm.pokepoke.feature.shop.impl.presentation.subscription.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PlanId
import com.khangtm.pokepoke.ui.translation.R

/** A null [planId] is a plan this version does not know. */
@Composable
internal fun planName(planId: PlanId?): String = stringResource(
    when (planId) {
        PlanId.MONTHLY -> R.string.shop_plan_monthly
        PlanId.YEARLY -> R.string.shop_plan_yearly
        null -> R.string.shop_plan_other
    },
)
