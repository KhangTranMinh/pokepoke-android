package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.component.image.Avatar
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceContent
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceUiAction

@Composable
internal fun FrameList(
    content: AppearanceContent.Ready,
    name: String,
    isSaving: Boolean,
    onAction: (AppearanceUiAction) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.appearance_frames),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        content.frames.forEach { frame ->
            ChoiceRow(
                choice = frame,
                name = stringResource(nameOf(frame.id)),
                isEnabled = !isSaving && !frame.isCurrent && (!frame.isLocked || content.canSubscribe),
                onClick = { onAction(AppearanceUiAction.PickFrame(frame.id)) },
            ) {
                Avatar(content.avatarImageUrl, initialOf(name), frame.id, PreviewSize)
            }
        }
    }
}

private fun nameOf(frameId: String?): Int = when (frameId) {
    "basic" -> R.string.appearance_frame_basic
    "gold" -> R.string.appearance_frame_gold
    else -> R.string.appearance_frame_none
}

private val PreviewSize = 40.dp
