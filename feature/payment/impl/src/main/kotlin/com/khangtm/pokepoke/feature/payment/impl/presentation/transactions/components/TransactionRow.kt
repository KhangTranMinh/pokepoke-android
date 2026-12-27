package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentTransaction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.failureText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planDateText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.priceText
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R
import kotlin.math.abs

/**
 * One charge or refund. Everything is stacked, so a large font never squeezes the amount. A failed charge added no
 * credit, so it shows none.
 */
@Composable
internal fun TransactionRow(item: PaymentTransaction) {
    val isFailed = item.status == TransactionStatus.FAILED
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.md),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        Text(kindText(item.kind), style = MaterialTheme.typography.titleMedium)
        productText(item)?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        Text(
            text = priceText(item.amountVnd),
            style = MaterialTheme.typography.titleLarge,
            color = if (isFailed) muted else MaterialTheme.colorScheme.onSurface,
        )
        item.creditChange?.let { change ->
            val signed = if (change > 0) "+" + countText(change) else countText(change)
            Text(
                text = stringResource(R.string.payment_pack_credits, signed),
                style = MaterialTheme.typography.bodyMedium,
                color = if (change > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        }
        if (isFailed) {
            val reason = item.failure?.let { failureText(it) }
            Text(
                text = if (reason == null) {
                    stringResource(R.string.payment_transaction_failed)
                } else {
                    stringResource(R.string.payment_transaction_failed_reason, reason)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        val start = item.periodStart
        val end = item.periodEnd
        if (start != null && end != null) {
            Text(
                text = planDateText(start, testMode = false) + " – " + planDateText(end, testMode = false),
                style = MaterialTheme.typography.bodySmall,
                color = muted,
            )
        }
        val date = planDateText(item.createdAt, testMode = false)
        Text(
            text = item.cardLast4?.let { date + " · •••• " + it } ?: date,
            style = MaterialTheme.typography.bodySmall,
            color = muted,
        )
    }
}

@Composable
private fun kindText(kind: TransactionKind): String = stringResource(
    when (kind) {
        TransactionKind.TOPUP -> R.string.payment_transaction_topup
        TransactionKind.SUBSCRIPTION_PURCHASE -> R.string.payment_transaction_subscription_purchase
        TransactionKind.SUBSCRIPTION_RENEWAL -> R.string.payment_transaction_subscription_renewal
        TransactionKind.REFUND -> R.string.payment_transaction_refund
        TransactionKind.OTHER -> R.string.payment_transaction_other
    },
)

/** What was bought; null when this version cannot name it. */
@Composable
private fun productText(item: PaymentTransaction): String? {
    val credits = item.credits
    if (credits != null) return stringResource(R.string.payment_transaction_pack, countText(abs(credits)))
    return PlanId.of(item.productId)?.let { planName(it) }
}
