package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanAction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanOffer
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.priceText
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val ProgressSize = 24.dp

/** One plan: a card to press when pressing it does something, else only shown. */
@Composable
internal fun PlanOfferRow(offer: PlanOffer, isBuying: Boolean, enabled: Boolean, onPress: () -> Unit) {
    val modifier = Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg)
    val content: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.padding(PokeSpacing.lg)) {
            Text(planName(offer.plan.id), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    if (offer.plan.id == PlanId.YEARLY) R.string.payment_price_year else R.string.payment_price_month,
                    priceText(offer.plan.priceVnd),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            hint(offer.action)?.let { Text(stringResource(it), style = MaterialTheme.typography.bodySmall) }
            if (isBuying) CircularProgressIndicator(Modifier.size(ProgressSize), strokeWidth = 2.dp)
        }
    }
    if (offer.action == PlanAction.NONE) {
        Card(modifier.semantics(mergeDescendants = true) {}, content = content)
    } else {
        Card(onClick = onPress, enabled = enabled, modifier = modifier, content = content)
    }
}

private fun hint(action: PlanAction): Int? = when (action) {
    PlanAction.SUBSCRIBE -> R.string.payment_action_subscribe
    PlanAction.UPGRADE -> R.string.payment_action_upgrade
    PlanAction.PAY_OWED -> R.string.payment_action_pay
    PlanAction.CHANGE_AT_PERIOD_END -> R.string.payment_action_change
    PlanAction.NONE -> null
}
