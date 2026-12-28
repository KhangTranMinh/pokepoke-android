package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentTransaction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.state.LoadMoreState
import java.time.Instant

private fun previewTransaction(
    id: String,
    kind: TransactionKind,
    amountVnd: Long,
    credits: Int? = null,
    productId: String = "credit_300",
    status: TransactionStatus = TransactionStatus.SUCCEEDED,
    failure: PaymentFailure? = null,
) = PaymentTransaction(
    id = id,
    kind = kind,
    productId = productId,
    amountVnd = amountVnd,
    status = status,
    failure = failure,
    cardLast4 = "0806",
    credits = credits,
    periodStart = Instant.parse("2027-02-20T08:01:00Z").takeIf { productId == "monthly" },
    periodEnd = Instant.parse("2027-03-20T08:01:00Z").takeIf { productId == "monthly" },
    createdAt = Instant.parse("2027-02-20T08:01:05Z"),
)

private val previewTopUps = listOf(
    previewTransaction("1", TransactionKind.REFUND, -25_000, credits = -300),
    previewTransaction("2", TransactionKind.TOPUP, 25_000, credits = 300),
    previewTransaction(
        "4", TransactionKind.TOPUP, 70_000, credits = 1_000,
        status = TransactionStatus.FAILED, failure = PaymentFailure.CARD_DECLINED,
    ),
    previewTransaction("5", TransactionKind.OTHER, 10_000, productId = "gift"),
)

private val previewPlans = listOf(
    previewTransaction("6", TransactionKind.REFUND, -99_000, productId = "monthly"),
    previewTransaction(
        "3", TransactionKind.SUBSCRIPTION_RENEWAL, 99_000, productId = "monthly",
        status = TransactionStatus.FAILED, failure = PaymentFailure.INSUFFICIENT_FUNDS,
    ),
    previewTransaction("7", TransactionKind.SUBSCRIPTION_RENEWAL, 99_000, productId = "monthly"),
    previewTransaction("8", TransactionKind.SUBSCRIPTION_PURCHASE, 99_000, productId = "monthly"),
)

private fun topUpsState(content: TransactionsContent) = TransactionsUiState(topUps = TransactionsTab(content))

internal val itemsPreviewState = topUpsState(TransactionsContent.Items(previewTopUps, LoadMoreState.EndReached))

internal val plansPreviewState = TransactionsUiState(
    selected = TransactionType.SUBSCRIPTION,
    plans = TransactionsTab(TransactionsContent.Items(previewPlans, LoadMoreState.EndReached)),
)

internal val moreErrorPreviewState = topUpsState(
    TransactionsContent.Items(previewTopUps.take(2), LoadMoreState.Error(AppError.NoConnection)),
)

internal val emptyPreviewState = topUpsState(TransactionsContent.Empty)

internal val errorPreviewState = topUpsState(TransactionsContent.Error(AppError.NoConnection))

@Composable
private fun Preview(state: TransactionsUiState) = PokeTheme {
    TransactionsScreen(state, onAction = {}, SnackbarHostState())
}

@PreviewLightDark
@Composable
private fun ItemsPreview() = Preview(itemsPreviewState)

@PreviewLightDark
@Composable
private fun PlansPreview() = Preview(plansPreviewState)

@PreviewLightDark
@Composable
private fun EmptyPreview() = Preview(emptyPreviewState)

@PreviewLightDark
@Composable
private fun ErrorPreview() = Preview(errorPreviewState)
