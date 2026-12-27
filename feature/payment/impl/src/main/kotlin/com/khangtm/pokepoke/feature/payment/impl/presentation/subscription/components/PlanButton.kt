package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val MinHeight = 48.dp
private val ProgressSize = 20.dp

/**
 * The bottom of a plan: the button for what can be done with it, or what it already is. The label wraps and the button
 * grows rather than cut it.
 */
@Composable
internal fun PlanButton(column: PlanColumn, onPress: () -> Unit, modifier: Modifier = Modifier) {
    val action = column.offer.action
    val label = when (action) {
        PlanAction.SUBSCRIBE -> R.string.payment_action_subscribe
        PlanAction.UPGRADE -> R.string.payment_action_upgrade
        PlanAction.PAY_OWED -> R.string.payment_action_pay
        PlanAction.CHANGE_AT_PERIOD_END -> R.string.payment_action_change
        PlanAction.NONE -> null
    }
    if (label == null) {
        val state = when {
            column.isCurrent -> R.string.payment_plan_in_use
            column.isNext -> R.string.payment_plan_from_next
            else -> return
        }
        val description = stringResource(
            R.string.payment_a11y_pair,
            planName(column.offer.plan.id),
            stringResource(state),
        )
        Text(
            text = stringResource(state),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = MinHeight)
                .wrapContentHeight()
                .semantics(mergeDescendants = true) { contentDescription = description },
        )
        return
    }
    val description = stringResource(R.string.payment_a11y_pair, planName(column.offer.plan.id), stringResource(label))
    val buttonModifier = modifier
        .fillMaxWidth()
        .heightIn(min = MinHeight)
        .semantics { contentDescription = description }
    val padding = PaddingValues(horizontal = PokeSpacing.sm, vertical = PokeSpacing.sm)
    val content: @Composable () -> Unit = {
        if (column.isBuying) {
            val loading = stringResource(R.string.designsystem_loading)
            CircularProgressIndicator(
                modifier = Modifier.size(ProgressSize).semantics { contentDescription = loading },
                strokeWidth = 2.dp,
                color = LocalContentColor.current,
            )
        } else {
            Text(stringResource(label), textAlign = TextAlign.Center)
        }
    }
    val click = { if (!column.isBuying) onPress() }
    if (action == PlanAction.CHANGE_AT_PERIOD_END) {
        OutlinedButton(click, buttonModifier, enabled = column.enabled, contentPadding = padding) { content() }
    } else {
        Button(click, buttonModifier, enabled = column.enabled || column.isBuying, contentPadding = padding) { content() }
    }
}
