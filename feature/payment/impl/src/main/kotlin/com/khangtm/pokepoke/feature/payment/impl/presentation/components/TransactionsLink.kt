package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R

/** The row that opens the transaction history. */
@Composable
internal fun TransactionsLink(onClick: () -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.payment_transactions_title),
        leadingIcon = PokeIcons.Transactions,
        trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
        onClick = onClick,
    )
}
