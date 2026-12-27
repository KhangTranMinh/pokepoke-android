package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import com.khangtm.pokepoke.feature.shop.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.shop.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PendingPayment
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiState

private val previewPacks = ShopPacks.Loaded(
    listOf(
        CreditPack("credit_100", 100, 10_000),
        CreditPack("credit_300", 300, 25_000),
        CreditPack("credit_1000", 1000, 70_000),
    ),
)

internal val shopPreviewState = ShopUiState(packs = previewPacks, balance = CreditBalance(120, isStale = false))

internal val unfinishedPreviewState = shopPreviewState.copy(
    payment = PaymentUiState(
        progress = PaymentProgress(
            pending = PendingPayment("u1", "p1", "credit_300", "https://example.com/pay"),
            latest = Payment("p1", "credit_300", PaymentStatus.PENDING, PaymentFailure.CARD_DECLINED, null),
        ),
    ),
)

internal val succeededPreviewState = shopPreviewState.copy(
    payment = PaymentUiState(
        progress = PaymentProgress(result = Payment("p1", "credit_300", PaymentStatus.SUCCEEDED, null, 420)),
    ),
)

@PreviewLightDark
@Composable
private fun ShopPreview() = PokeTheme { ShopScreen(shopPreviewState, onAction = {}) }

@PreviewLightDark
@Composable
private fun UnfinishedPreview() = PokeTheme { ShopScreen(unfinishedPreviewState, onAction = {}) }

@PreviewLightDark
@Composable
private fun SucceededPreview() = PokeTheme { ShopScreen(succeededPreviewState, onAction = {}) }
