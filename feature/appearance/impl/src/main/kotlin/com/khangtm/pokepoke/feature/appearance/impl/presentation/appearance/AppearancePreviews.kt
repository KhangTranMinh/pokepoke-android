package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

private fun choice(
    id: String?,
    requiredPlan: PlanTier? = null,
    isCurrent: Boolean = false,
    isWaiting: Boolean = false,
    isLocked: Boolean = false,
) = AppearanceChoice(id, requiredPlan, isCurrent, isWaiting, isLocked)

/** The default and the six themes of the server, in its order. */
private fun themeChoices(current: String?, waiting: String? = null, locked: Boolean = false) =
    listOf(choice(null, isCurrent = current == null)) +
        listOf("fire", "water", "grass", "electric", "psychic", "dragon").mapIndexed { index, id ->
            val plan = if (index < MONTHLY_THEMES) PlanTier.MONTHLY else PlanTier.YEARLY
            choice(id, plan, isCurrent = id == current, isWaiting = id == waiting, isLocked = locked)
        }

private const val MONTHLY_THEMES = 3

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
        themes = themeChoices(current = null, waiting = "water", locked = true),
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
        themes = themeChoices(current = "water"),
        canSubscribe = true,
    ),
)

@PreviewLightDark
@Composable
private fun LockedPreview() = PokeTheme { AppearanceScreen(lockedPreviewState, onAction = {}, SnackbarHostState()) }

@PreviewLightDark
@Composable
private fun UnlockedPreview() = PokeTheme { AppearanceScreen(unlockedPreviewState, onAction = {}, SnackbarHostState()) }
