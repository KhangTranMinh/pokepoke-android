package com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.CreditRow
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.ProfileUiAction
import com.khangtm.pokepoke.ui.designsystem.CreditIcon
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun Credit(row: CreditRow, onAction: (ProfileUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.credit_title),
        supporting = row.balance?.let {
            if (it.isStale) stringResource(R.string.credit_balance_stale, it.balance) else it.balance.toString()
        },
        leading = { CreditIcon() },
        trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
        onClick = { onAction(ProfileUiAction.OpenCredit) },
    )
}
