package com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.ProfileUiAction
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.SubscriptionRow
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun Subscription(row: SubscriptionRow, onAction: (ProfileUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.payment_subscription_title),
        supporting = when (row.plan) {
            PlanTier.MONTHLY -> stringResource(R.string.payment_plan_monthly)
            PlanTier.YEARLY -> stringResource(R.string.payment_plan_yearly)
            PlanTier.NONE, null -> null
        },
        leadingIcon = PokeIcons.Subscription,
        trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
        onClick = { onAction(ProfileUiAction.OpenSubscription) },
    )
}
