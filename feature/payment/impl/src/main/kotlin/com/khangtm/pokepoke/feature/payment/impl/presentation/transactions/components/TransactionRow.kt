package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.components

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
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.component.PokeSplitRow
import com.khangtm.pokepoke.ui.designsystem.theme.creditGain
import com.khangtm.pokepoke.ui.translation.R
import kotlin.math.abs

/**
 * One charge or refund in two lines: what and how much; when, with which card, and the credit it added or took back. A
 * failed charge added no credit and says why on a third line.
 */
@Composable
internal fun TransactionRow(item: PaymentTransaction) {
    val isFailed = item.status == TransactionStatus.FAILED
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm),
    ) {
        PokeSplitRow(
            start = { Text(productText(item), style = MaterialTheme.typography.bodyLarge) },
            end = {
                Text(
                    text = priceText(item.amountVnd),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFailed) muted else MaterialTheme.colorScheme.onSurface,
                )
            },
        )
        PokeSplitRow(
            start = {
                val date = planDateText(item.createdAt, testMode = false)
                Text(
                    text = item.cardLast4?.let { date + " ·\u00A0••••\u00A0" + it } ?: date,
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                )
            },
            end = {
                item.creditChange?.let { change ->
                    val signed = if (change > 0) "+" + countText(change) else countText(change)
                    Text(
                        text = stringResource(R.string.payment_pack_credits, signed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (change > 0) creditGain else muted,
                    )
                }
            },
        )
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
    }
}

/** What was bought, saying so when it is a renewal or a refund; the kind when this version cannot name the product. */
@Composable
private fun productText(item: PaymentTransaction): String {
    val credits = item.credits
    val product = if (credits != null) {
        stringResource(R.string.payment_transaction_pack, countText(abs(credits)))
    } else {
        PlanId.of(item.productId)?.let { planName(it) }
    }
    return when {
        product == null || item.kind == TransactionKind.OTHER -> kindText(item.kind)
        item.kind == TransactionKind.SUBSCRIPTION_RENEWAL ->
            stringResource(R.string.payment_transaction_renewal_of, product)
        item.kind == TransactionKind.REFUND -> stringResource(R.string.payment_transaction_refund_of, product)
        else -> product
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
