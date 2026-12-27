package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.common.Avatar
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceContent
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceUiAction
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.FrameChoice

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
            val isEnabled = !isSaving && !frame.isCurrent && (!frame.isLocked || content.canSubscribe)
            val supporting = supportingOf(frame)
            ListItem(
                headlineContent = { Text(stringResource(nameOf(frame.id))) },
                supportingContent = supporting?.let { { Text(it) } },
                leadingContent = { Avatar(content.avatarImageUrl, initialOf(name), frame.id, PreviewSize) },
                trailingContent = {
                    if (frame.isCurrent) {
                        Icon(PokeIcons.Check, contentDescription = stringResource(R.string.appearance_in_use))
                    } else if (frame.isLocked) {
                        Icon(PokeIcons.Lock, contentDescription = stringResource(R.string.appearance_locked))
                    }
                },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
                modifier = Modifier.clickable(enabled = isEnabled) { onAction(AppearanceUiAction.PickFrame(frame.id)) },
            )
        }
    }
}

private fun nameOf(frameId: String?): Int = when (frameId) {
    "basic" -> R.string.appearance_frame_basic
    "gold" -> R.string.appearance_frame_gold
    else -> R.string.appearance_frame_none
}

/** The plan a row needs, and that a picked one comes back with it. */
@Composable
private fun supportingOf(frame: FrameChoice): String? {
    val plan = frame.requiredPlan?.let { needsPlanText(it) }
    val waiting = if (frame.isWaiting) stringResource(R.string.appearance_waiting) else null
    return listOfNotNull(plan, waiting).joinToString(" · ").ifEmpty { null }
}

private val PreviewSize = 40.dp
