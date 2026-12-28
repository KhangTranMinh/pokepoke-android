package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PendingPayment
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState

private val previewPacks = TopUpPacks.Loaded(
    listOf(
        CreditPack("credit_100", 100, 10_000),
        CreditPack("credit_300", 300, 25_000),
        CreditPack("credit_1000", 1000, 70_000),
    ),
)

internal val topUpPreviewState = TopUpUiState(isEnabled = true, packs = previewPacks)

internal val processingPreviewState = topUpPreviewState.copy(
    payment = PaymentUiState(
        progress = PaymentProgress(
            pending = PendingPayment("u1", "p1"),
            latest = Payment("p1", "credit_300", PaymentStatus.PROCESSING, null),
        ),
    ),
)

internal val succeededPreviewState = topUpPreviewState.copy(
    payment = PaymentUiState(
        progress = PaymentProgress(result = Payment("p1", "credit_300", PaymentStatus.SUCCEEDED, 420)),
    ),
)

/** The `topup` flag off with a payment being processed. */
internal val topUpOffPreviewState = processingPreviewState.copy(isEnabled = false)

@PreviewLightDark
@Composable
private fun TopUpPreview() = PokeTheme { TopUpSection(topUpPreviewState, onAction = {}) }

@PreviewLightDark
@Composable
private fun ProcessingPreview() = PokeTheme { TopUpSection(processingPreviewState, onAction = {}) }

@PreviewLightDark
@Composable
private fun SucceededPreview() = PokeTheme { TopUpSection(succeededPreviewState, onAction = {}) }
