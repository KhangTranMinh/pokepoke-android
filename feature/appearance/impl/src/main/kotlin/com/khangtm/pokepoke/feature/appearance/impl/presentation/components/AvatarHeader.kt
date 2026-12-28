package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.component.image.Avatar
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceContent
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceUiAction

@Composable
internal fun AvatarHeader(
    content: AppearanceContent.Ready,
    name: String,
    isSaving: Boolean,
    onAction: (AppearanceUiAction) -> Unit,
) {
    Avatar(content.avatarImageUrl, initialOf(name), content.frameId, AvatarSize)
    Text(name, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    if (isSaving) CircularProgressIndicator(Modifier.size(SpinnerSize))
    PokeSecondaryButton(
        text = stringResource(R.string.appearance_pick_avatar),
        onClick = { onAction(AppearanceUiAction.ChooseAvatar) },
        enabled = !isSaving,
    )
}

private val AvatarSize = 96.dp
private val SpinnerSize = 24.dp
