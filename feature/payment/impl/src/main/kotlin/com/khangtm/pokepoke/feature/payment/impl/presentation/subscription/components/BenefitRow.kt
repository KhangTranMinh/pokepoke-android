package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.feature.payment.impl.domain.model.BenefitKey
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** As the M3 disabled content. */
private const val UNAVAILABLE_ALPHA = 0.38f

/** One benefit for free, monthly and yearly, one per line so a large font fits. Dimmed when Android does not have it. */
@Composable
internal fun BenefitRow(benefit: PlanBenefit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = PokeSpacing.lg)
            .semantics(mergeDescendants = true) {}
            .alpha(if (benefit.isAvailableHere) 1f else UNAVAILABLE_ALPHA),
    ) {
        Text(stringResource(title(benefit.key)), style = MaterialTheme.typography.titleSmall)
        if (benefit.isAvailableHere) {
            Tier(R.string.payment_tier_free, benefit.free, benefit.key)
            Tier(R.string.payment_plan_monthly, benefit.monthly, benefit.key)
            Tier(R.string.payment_plan_yearly, benefit.yearly, benefit.key)
        } else {
            Text(stringResource(R.string.payment_not_available), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Tier(name: Int, value: Int, key: BenefitKey) {
    val text = when {
        value == PlanBenefit.ALL -> stringResource(R.string.payment_value_all)
        value == PlanBenefit.NONE -> stringResource(R.string.payment_value_none)
        key == BenefitKey.REWARD_DISCOUNT_PERCENT -> stringResource(R.string.payment_value_percent, countText(value))
        else -> countText(value)
    }
    Text(stringResource(R.string.payment_tier, stringResource(name), text), style = MaterialTheme.typography.bodyMedium)
}

private fun title(key: BenefitKey): Int = when (key) {
    BenefitKey.REWARD_DISCOUNT_PERCENT -> R.string.payment_benefit_reward_discount_percent
    BenefitKey.QUIZ_RETRIES -> R.string.payment_benefit_quiz_retries
    BenefitKey.AVATAR_FRAMES -> R.string.payment_benefit_avatar_frames
    BenefitKey.THEMES -> R.string.payment_benefit_themes
    BenefitKey.APP_ICONS -> R.string.payment_benefit_app_icons
}
