package com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.ProfileUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R

/** The whole row toggles, so TalkBack reads one switch with its explanation. */
@Composable
internal fun ShareUsage(enabled: Boolean, onAction: (ProfileUiAction) -> Unit) {
    PokeListItem(
        headline = stringResource(R.string.profile_share_usage),
        modifier = Modifier.toggleable(value = enabled, role = Role.Switch) {
            onAction(ProfileUiAction.SetShareUsage(it))
        },
        supporting = stringResource(R.string.profile_share_usage_description),
        leadingIcon = PokeIcons.Analytics,
        trailing = { Switch(checked = enabled, onCheckedChange = null) },
    )
}
