package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Subscription
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planDayText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.SubscriptionUiAction
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.component.PokeSplitRow
import com.khangtm.pokepoke.ui.translation.R

private val ProgressSize = 20.dp

/**
 * The plan of the user in as little room as its state needs (backend `docs/api.md` §19.3): the plan and the card with
 * what can be done, then when it renews or ends.
 */
@Composable
internal fun CurrentPlanSection(
    subscription: Subscription?,
    isWorking: Boolean,
    onAction: (SubscriptionUiAction) -> Unit,
) {
    Card(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg).semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(Modifier.padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm)) {
            if (subscription == null) {
                Text(
                    text = stringResource(R.string.payment_no_plan),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = PokeSpacing.sm),
                )
            } else {
                Details(subscription, isWorking, onAction)
            }
        }
    }
}

@Composable
private fun Details(subscription: Subscription, isWorking: Boolean, onAction: (SubscriptionUiAction) -> Unit) {
    val status = subscription.status
    PokeSplitRow(
        start = {
            val name = planName(subscription.planId)
            Text(
                text = subscription.cardLast4?.let { name + "\u00A0·\u00A0••••\u00A0" + it } ?: name,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        end = { MainAction(status, isWorking, onAction) },
    )
    val testMode = subscription.testMode
    val end = planDayText(subscription.currentPeriodEnd, testMode)
    val line = when (status) {
        SubscriptionStatus.ACTIVE -> stringResource(R.string.payment_renews_at, end)
        SubscriptionStatus.CANCELED ->
            stringResource(R.string.payment_status_canceled) + " · " + stringResource(R.string.payment_ends_at, end)
        SubscriptionStatus.PAST_DUE -> stringResource(R.string.payment_status_past_due) + " · " + stringResource(
            R.string.payment_grace_until,
            planDayText(subscription.graceEndsAt ?: subscription.currentPeriodEnd, testMode),
        )
        SubscriptionStatus.EXPIRED -> stringResource(R.string.payment_expired_at, end)
        SubscriptionStatus.UNKNOWN -> stringResource(R.string.payment_status_unknown)
    }
    Text(
        text = line,
        style = MaterialTheme.typography.bodyMedium,
        color = if (status == SubscriptionStatus.PAST_DUE) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
    val next = subscription.nextPlanId
    val current = subscription.planId
    val canChange = status != SubscriptionStatus.EXPIRED && status != SubscriptionStatus.UNKNOWN
    if (next != null && canChange) {
        HorizontalDivider(Modifier.padding(top = PokeSpacing.sm))
        PokeSplitRow(
            start = {
                Text(
                    text = stringResource(R.string.payment_next_plan, planName(next)),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            end = {
                if (current != null) {
                    TextButton(onClick = { onAction(SubscriptionUiAction.ChangePlan(current)) }, enabled = !isWorking) {
                        Text(stringResource(R.string.payment_keep_plan))
                    }
                }
            },
        )
    }
    if (testMode) Text(stringResource(R.string.payment_test_mode), style = MaterialTheme.typography.bodySmall)
}

/** Cancel while the plan renews, resume after it was canceled; a spinner while either runs. */
@Composable
private fun MainAction(status: SubscriptionStatus, isWorking: Boolean, onAction: (SubscriptionUiAction) -> Unit) {
    val cancels = status == SubscriptionStatus.ACTIVE || status == SubscriptionStatus.PAST_DUE
    if (!cancels && status != SubscriptionStatus.CANCELED) return
    if (isWorking) {
        val description = stringResource(R.string.designsystem_loading)
        CircularProgressIndicator(
            modifier = Modifier.size(ProgressSize).semantics { contentDescription = description },
            strokeWidth = 2.dp,
        )
        return
    }
    if (cancels) {
        val description = stringResource(R.string.payment_cancel)
        TextButton(
            onClick = { onAction(SubscriptionUiAction.Cancel) },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.semantics { contentDescription = description },
        ) {
            Text(stringResource(R.string.payment_cancel_short))
        }
    } else {
        TextButton(onClick = { onAction(SubscriptionUiAction.Resume) }) {
            Text(stringResource(R.string.payment_resume))
        }
    }
}
