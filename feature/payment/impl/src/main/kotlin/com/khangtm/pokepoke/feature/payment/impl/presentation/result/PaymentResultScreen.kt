package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.ui.designsystem.component.PokeDialog
import com.khangtm.pokepoke.ui.translation.R

/** The dialog of a successful payment; nothing without one. Only its button and back close it. */
@Composable
internal fun PaymentResultScreen(state: PaymentResultUiState, onAction: (PaymentResultUiAction) -> Unit) {
    val success = state.success ?: return
    PokeDialog(
        title = stringResource(R.string.payment_succeeded),
        text = successText(success),
        confirmText = stringResource(R.string.payment_done),
        onConfirm = { onAction(PaymentResultUiAction.Dismiss) },
        dismissOnClickOutside = false,
    )
}

/** A plan is named; a pack says what was added and the new balance, each only when known. */
@Composable
private fun successText(success: PaymentSuccess): String {
    val plan = PlanId.of(success.productId)
    if (plan != null) {
        val name = when (plan) {
            PlanId.MONTHLY -> R.string.payment_column_monthly
            PlanId.YEARLY -> R.string.payment_column_yearly
        }
        return stringResource(R.string.payment_success_plan, stringResource(name))
    }
    val added = success.credits?.let { stringResource(R.string.payment_success_credits, countText(it)) }
    val balance = success.creditBalance?.let { stringResource(R.string.payment_new_balance, countText(it)) }
    return listOfNotNull(added, balance).joinToString(" ")
}
