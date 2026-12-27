package com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.ProfileUiAction
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.PromotionsRow
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R

/** The whole row toggles, as [ShareUsage]; dimmed and not to be pressed while the value is not known. */
@Composable
internal fun Promotions(row: PromotionsRow, onAction: (ProfileUiAction) -> Unit) {
    val checked = row.enabled == true
    PokeListItem(
        headline = stringResource(R.string.profile_promotions),
        modifier = Modifier.toggleable(value = checked, enabled = row.enabled != null, role = Role.Switch) {
            onAction(ProfileUiAction.SetPromotions(it))
        },
        supporting = stringResource(R.string.profile_promotions_description),
        leadingIcon = PokeIcons.Promotions,
        trailing = { Switch(checked = checked, onCheckedChange = null, enabled = row.enabled != null) },
    )
}
