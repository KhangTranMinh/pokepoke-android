package com.khangtm.pokepoke.feature.me.impl.presentation.me.components

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.khangtm.pokepoke.feature.me.impl.presentation.me.MeUiAction
import com.khangtm.pokepoke.ui.designsystem.component.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

/** The whole row toggles, so TalkBack reads one switch with its explanation. */
@Composable
internal fun ShareUsage(enabled: Boolean, onAction: (MeUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.me_share_usage),
        modifier = Modifier.toggleable(value = enabled, role = Role.Switch) {
            onAction(MeUiAction.SetShareUsage(it))
        },
        supporting = stringResource(R.string.me_share_usage_description),
        leadingIcon = PokeIcons.Analytics,
        trailing = { Switch(checked = enabled, onCheckedChange = null) },
    )
}
