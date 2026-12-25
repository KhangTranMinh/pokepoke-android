package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostCallbacks
import com.khangtm.pokepoke.rewards.HostConfig
import com.khangtm.pokepoke.rewards.RewardsPage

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
    // The configuration has the per-app language.
    val language = if (LocalConfiguration.current.locales[0].language == "vi") "vi" else "en"
    val currentOnAction by rememberUpdatedState(onAction)
    val callbacks = remember {
        object : HostCallbacks {
            override fun onClose() = currentOnAction(CrossPlatformDemoUiAction.Close)
            override fun onOpenTopup() = currentOnAction(CrossPlatformDemoUiAction.OpenTopup)
            override fun onCreditChanged(balance: Int) =
                currentOnAction(CrossPlatformDemoUiAction.CreditChanged(balance))

            override fun onScreenViewed(screen: String) =
                currentOnAction(CrossPlatformDemoUiAction.ScreenViewed(screen))
        }
    }
    RewardsPage(
        hostApi = hostApi,
        config = HostConfig(language, darkTheme, state.themeId, state.startPath),
        callbacks = callbacks,
        modifier = modifier,
    )
}
