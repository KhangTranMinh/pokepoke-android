package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentTransaction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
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

private val previewLines = listOf(
    previewTransaction("1", TransactionKind.REFUND, -25_000, credits = -300),
    previewTransaction("2", TransactionKind.TOPUP, 25_000, credits = 300),
    previewTransaction(
        "3", TransactionKind.SUBSCRIPTION_RENEWAL, 99_000, productId = "monthly",
        status = TransactionStatus.FAILED, failure = PaymentFailure.INSUFFICIENT_FUNDS,
    ),
    previewTransaction(
        "4", TransactionKind.TOPUP, 70_000, credits = 1_000,
        status = TransactionStatus.FAILED, failure = PaymentFailure.CARD_DECLINED,
    ),
    previewTransaction("5", TransactionKind.OTHER, 10_000, productId = "gift"),
)

internal val itemsPreviewState =
    TransactionsUiState(TransactionsContent.Items(previewLines, LoadMoreState.EndReached))

internal val moreErrorPreviewState = TransactionsUiState(
    TransactionsContent.Items(previewLines.take(2), LoadMoreState.Error(AppError.NoConnection)),
)

internal val emptyPreviewState = TransactionsUiState(TransactionsContent.Empty)

internal val errorPreviewState = TransactionsUiState(TransactionsContent.Error(AppError.NoConnection))

@Composable
private fun Preview(state: TransactionsUiState) = PokeTheme {
    TransactionsScreen(state, onAction = {}, SnackbarHostState())
}

@PreviewLightDark
@Composable
private fun ItemsPreview() = Preview(itemsPreviewState)

@PreviewLightDark
@Composable
private fun EmptyPreview() = Preview(emptyPreviewState)

@PreviewLightDark
@Composable
private fun ErrorPreview() = Preview(errorPreviewState)
