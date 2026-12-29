package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

internal val packSuccessPreviewState = PaymentResultUiState(PaymentSuccess("p1", "credit_300", 300, 420))

internal val planSuccessPreviewState = PaymentResultUiState(PaymentSuccess("p1", "yearly", null, null))

@PreviewLightDark
@Composable
private fun PackPreview() = PokeTheme { PaymentResultScreen(packSuccessPreviewState, onAction = {}) }

@PreviewLightDark
@Composable
private fun PlanPreview() = PokeTheme { PaymentResultScreen(planSuccessPreviewState, onAction = {}) }
