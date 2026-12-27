package com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.ProfileUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R

/** Every payment with real money: top-ups and plans. */
@Composable
internal fun PaymentHistory(onAction: (ProfileUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.payment_transactions_title),
        leadingIcon = PokeIcons.Transactions,
        trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
        onClick = { onAction(ProfileUiAction.OpenPaymentHistory) },
    )
}
