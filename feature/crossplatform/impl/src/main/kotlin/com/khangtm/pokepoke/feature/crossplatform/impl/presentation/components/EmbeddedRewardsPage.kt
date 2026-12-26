package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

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
 * The page of the library, told the language and the theme of the app. The page handles system back while it has a
 * screen to go back to; otherwise back is the app's (`NavDisplay`).
 */
@Composable
internal fun EmbeddedRewardsPage(
    hostApi: HostApi,
    startPath: String,
    themeId: String?,
    onClose: () -> Unit,
    onOpenTopup: () -> Unit,
    onCreditChanged: (Int) -> Unit,
    onScreenViewed: (String) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    // The configuration has the per-app language.
    val language = if (LocalConfiguration.current.locales[0].language == "vi") "vi" else "en"
    val close by rememberUpdatedState(onClose)
    val openTopup by rememberUpdatedState(onOpenTopup)
    val creditChanged by rememberUpdatedState(onCreditChanged)
    val screenViewed by rememberUpdatedState(onScreenViewed)
    val callbacks = remember {
        object : HostCallbacks {
            override fun onClose() = close()
            override fun onOpenTopup() = openTopup()
            override fun onCreditChanged(balance: Int) = creditChanged(balance)
            override fun onScreenViewed(screen: String) = screenViewed(screen)
        }
    }
    RewardsPage(
        hostApi = hostApi,
        config = HostConfig(language, darkTheme, themeId, startPath),
        callbacks = callbacks,
        modifier = modifier,
    )
}
