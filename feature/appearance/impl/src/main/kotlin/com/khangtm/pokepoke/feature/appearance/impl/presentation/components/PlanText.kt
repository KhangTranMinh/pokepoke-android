package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.ui.translation.R

/** "Needs the … plan"; a plan this version does not know is just "a subscription". */
@Composable
internal fun needsPlanText(tier: PlanTier?): String = stringResource(
    when (tier) {
        PlanTier.MONTHLY -> R.string.appearance_requires_monthly
        PlanTier.YEARLY -> R.string.appearance_requires_yearly
        PlanTier.NONE, null -> R.string.appearance_requires_plan
    },
)
