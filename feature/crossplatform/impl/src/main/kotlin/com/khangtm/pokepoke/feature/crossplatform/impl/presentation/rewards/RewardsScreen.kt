package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.EmbeddedRewardsPage
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.ui.state.MessageEffect

/** The reward shop: the page of the library over the whole screen, with the messages of the app above it. */
@Composable
internal fun RewardsScreen(
    state: RewardsUiState,
    hostApi: HostApi,
    onAction: (RewardsUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    showBadge: Boolean,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(RewardsUiAction.MessageShown) },
    )
    Box(modifier.fillMaxSize()) {
        EmbeddedRewardsPage(
            hostApi = hostApi,
            startPath = state.startPath,
            themeId = state.themeId,
            showBadge = showBadge,
            onClose = { onAction(RewardsUiAction.Close) },
            onOpenTopup = { onAction(RewardsUiAction.OpenTopup) },
            onCreditChanged = { onAction(RewardsUiAction.CreditChanged(it)) },
            onScreenViewed = { onAction(RewardsUiAction.ScreenViewed(it)) },
            modifier = Modifier.fillMaxSize(),
            darkTheme = darkTheme,
        )
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
}
