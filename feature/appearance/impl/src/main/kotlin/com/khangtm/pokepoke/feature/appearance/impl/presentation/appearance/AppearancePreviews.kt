package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.feature.shop.api.PlanTier
import com.khangtm.pokepoke.ui.designsystem.PokeTheme

private fun choice(
    id: String?,
    requiredPlan: PlanTier? = null,
    isCurrent: Boolean = false,
    isWaiting: Boolean = false,
    isLocked: Boolean = false,
) = FrameChoice(id, requiredPlan, isCurrent, isWaiting, isLocked)

/** Without a plan: both frames locked, the gold one picked before. */
internal val lockedPreviewState = AppearanceUiState(
    content = AppearanceContent.Ready(
        avatarImageUrl = null,
        frameId = null,
        frames = listOf(
            choice(null, isCurrent = true),
            choice("basic", PlanTier.MONTHLY, isLocked = true),
            choice("gold", PlanTier.YEARLY, isWaiting = true, isLocked = true),
        ),
        canSubscribe = true,
    ),
    name = "Ash Ketchum",
)

/** With a yearly plan, wearing the gold frame. */
internal val unlockedPreviewState = lockedPreviewState.copy(
    content = AppearanceContent.Ready(
        avatarImageUrl = null,
        frameId = "gold",
        frames = listOf(
            choice(null),
            choice("basic", PlanTier.MONTHLY),
            choice("gold", PlanTier.YEARLY, isCurrent = true),
        ),
        canSubscribe = true,
    ),
)

@PreviewLightDark
@Composable
private fun LockedPreview() = PokeTheme { AppearanceScreen(lockedPreviewState, onAction = {}, SnackbarHostState()) }

@PreviewLightDark
@Composable
private fun UnlockedPreview() = PokeTheme { AppearanceScreen(unlockedPreviewState, onAction = {}, SnackbarHostState()) }
