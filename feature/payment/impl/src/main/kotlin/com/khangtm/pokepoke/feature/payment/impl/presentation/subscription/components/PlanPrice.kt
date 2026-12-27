package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionPlan
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.priceText
import com.khangtm.pokepoke.ui.translation.R

/** `99.000 ₫ / tháng`. */
@Composable
internal fun planPriceText(plan: SubscriptionPlan): String = stringResource(
    if (plan.id == PlanId.YEARLY) R.string.payment_price_year else R.string.payment_price_month,
    priceText(plan.priceVnd),
)
