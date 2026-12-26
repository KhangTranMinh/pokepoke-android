package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.EmbeddedRewardsPage
import com.khangtm.pokepoke.rewards.HostApi

/**
 * The page of the library, told the language and the theme of the app. System back is the app's (`NavDisplay`).
 */
@Composable
internal fun CrossPlatformDemoScreen(
    state: CrossPlatformDemoUiState,
    hostApi: HostApi,
    onAction: (CrossPlatformDemoUiAction) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    EmbeddedRewardsPage(
        hostApi = hostApi,
        startPath = state.startPath,
        themeId = state.themeId,
        onClose = { onAction(CrossPlatformDemoUiAction.Close) },
        onOpenTopup = { onAction(CrossPlatformDemoUiAction.OpenTopup) },
        onCreditChanged = { onAction(CrossPlatformDemoUiAction.CreditChanged(it)) },
        onScreenViewed = { onAction(CrossPlatformDemoUiAction.ScreenViewed(it)) },
        modifier = modifier,
        darkTheme = darkTheme,
    )
}
