package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.BenefitKey
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.ui.translation.R

@StringRes
internal fun BenefitKey.title(): Int = when (this) {
    BenefitKey.REWARD_DISCOUNT_PERCENT -> R.string.payment_benefit_reward_discount_percent
    BenefitKey.QUIZ_RETRIES -> R.string.payment_benefit_quiz_retries
    BenefitKey.AVATAR_FRAMES -> R.string.payment_benefit_avatar_frames
    BenefitKey.THEMES -> R.string.payment_benefit_themes
    BenefitKey.APP_ICONS -> R.string.payment_benefit_app_icons
}

/** What [planId] gives of this benefit, as it is written in its cell. */
@Composable
internal fun PlanBenefit.valueText(planId: PlanId): String {
    val value = if (planId == PlanId.YEARLY) yearly else monthly
    return when {
        value == PlanBenefit.ALL -> stringResource(R.string.payment_value_all)
        value == PlanBenefit.NONE -> stringResource(R.string.payment_value_none)
        key == BenefitKey.REWARD_DISCOUNT_PERCENT -> stringResource(R.string.payment_value_percent, countText(value))
        else -> countText(value)
    }
}
