package com.khangtm.pokepoke.feature.me.impl.presentation.me.components

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.khangtm.pokepoke.feature.me.impl.presentation.me.MeUiAction
import com.khangtm.pokepoke.feature.me.impl.presentation.me.PromotionsRow
import com.khangtm.pokepoke.ui.designsystem.component.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

/** The whole row toggles, as [ShareUsage]; dimmed and not to be pressed while the value is not known. */
@Composable
internal fun Promotions(row: PromotionsRow, onAction: (MeUiAction) -> Unit) {
    val checked = row.enabled == true
    PokeListItem(
        headline = stringResource(R.string.me_promotions),
        modifier = Modifier.toggleable(value = checked, enabled = row.enabled != null, role = Role.Switch) {
            onAction(MeUiAction.SetPromotions(it))
        },
        supporting = stringResource(R.string.me_promotions_description),
        leadingIcon = PokeIcons.Promotions,
        trailing = { Switch(checked = checked, onCheckedChange = null, enabled = row.enabled != null) },
    )
}
