package com.khangtm.pokepoke.feature.me.impl.presentation.me.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.me.impl.presentation.me.MeUiAction
import com.khangtm.pokepoke.ui.designsystem.component.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

/** Every payment with real money: top-ups and plans. */
@Composable
internal fun PaymentHistory(onAction: (MeUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.payment_transactions_title),
        leadingIcon = PokeIcons.Transactions,
        trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
        onClick = { onAction(MeUiAction.OpenPaymentHistory) },
    )
}
