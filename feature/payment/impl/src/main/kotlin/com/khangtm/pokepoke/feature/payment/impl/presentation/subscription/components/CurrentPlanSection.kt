package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Subscription
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planDateText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.SubscriptionUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** The plan of the user in its state (backend `docs/api.md` §19.3), with what can be done about it. */
@Composable
internal fun CurrentPlanSection(
    subscription: Subscription?,
    isWorking: Boolean,
    onAction: (SubscriptionUiAction) -> Unit,
) {
    Card(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg).semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(Modifier.padding(PokeSpacing.lg), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
            Text(stringResource(R.string.payment_current_plan), style = MaterialTheme.typography.labelLarge)
            if (subscription == null) {
                Text(stringResource(R.string.payment_no_plan), style = MaterialTheme.typography.titleMedium)
            } else {
                Details(subscription, isWorking, onAction)
            }
        }
    }
}

@Composable
private fun Details(subscription: Subscription, isWorking: Boolean, onAction: (SubscriptionUiAction) -> Unit) {
    val status = subscription.status
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(planName(subscription.planId), style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(
                when (status) {
                    SubscriptionStatus.ACTIVE -> R.string.payment_status_active
                    SubscriptionStatus.CANCELED -> R.string.payment_status_canceled
                    SubscriptionStatus.PAST_DUE -> R.string.payment_status_past_due
                    SubscriptionStatus.EXPIRED -> R.string.payment_status_expired
                    SubscriptionStatus.UNKNOWN -> R.string.payment_status_unknown
                },
            ),
            color = if (status == SubscriptionStatus.PAST_DUE) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
    val testMode = subscription.testMode
    val end = planDateText(subscription.currentPeriodEnd, testMode)
    when (status) {
        SubscriptionStatus.ACTIVE -> Text(stringResource(R.string.payment_renews_at, end))
        SubscriptionStatus.CANCELED -> Text(stringResource(R.string.payment_ends_at, end))
        SubscriptionStatus.PAST_DUE -> Text(
            stringResource(
                R.string.payment_grace_until,
                planDateText(subscription.graceEndsAt ?: subscription.currentPeriodEnd, testMode),
            ),
        )
        SubscriptionStatus.EXPIRED -> Text(stringResource(R.string.payment_expired_at, end))
        SubscriptionStatus.UNKNOWN -> Unit
    }
    val next = subscription.nextPlanId
    val current = subscription.planId
    val hasActions = status != SubscriptionStatus.EXPIRED && status != SubscriptionStatus.UNKNOWN
    if (next != null && hasActions) {
        Text(stringResource(R.string.payment_next_plan, planName(next)))
        if (current != null) {
            PokeSecondaryButton(
                text = stringResource(R.string.payment_keep_plan),
                onClick = { onAction(SubscriptionUiAction.ChangePlan(current)) },
                enabled = !isWorking,
            )
        }
    }
    subscription.cardLast4?.let {
        Text(stringResource(R.string.payment_card, it), style = MaterialTheme.typography.bodySmall)
    }
    if (testMode) Text(stringResource(R.string.payment_test_mode), style = MaterialTheme.typography.bodySmall)
    when (status) {
        SubscriptionStatus.ACTIVE, SubscriptionStatus.PAST_DUE -> PokeSecondaryButton(
            text = stringResource(R.string.payment_cancel),
            onClick = { onAction(SubscriptionUiAction.Cancel) },
            loading = isWorking,
            contentColor = MaterialTheme.colorScheme.error,
        )
        SubscriptionStatus.CANCELED -> PokeSecondaryButton(
            text = stringResource(R.string.payment_resume),
            onClick = { onAction(SubscriptionUiAction.Resume) },
            loading = isWorking,
        )
        SubscriptionStatus.EXPIRED, SubscriptionStatus.UNKNOWN -> Unit
    }
}
