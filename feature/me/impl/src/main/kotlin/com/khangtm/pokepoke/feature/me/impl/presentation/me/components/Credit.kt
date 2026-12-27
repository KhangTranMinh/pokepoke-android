package com.khangtm.pokepoke.feature.me.impl.presentation.me.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.me.impl.presentation.me.CreditRow
import com.khangtm.pokepoke.feature.me.impl.presentation.me.MeUiAction
import com.khangtm.pokepoke.ui.designsystem.component.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.icon.CreditIcon
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun Credit(row: CreditRow, onAction: (MeUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.credit_title),
        supporting = row.balance?.let {
            if (it.isStale) stringResource(R.string.credit_balance_stale, it.balance) else it.balance.toString()
        },
        leading = { CreditIcon() },
        trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
        onClick = { onAction(MeUiAction.OpenCredit) },
    )
}
