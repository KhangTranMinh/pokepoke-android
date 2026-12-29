package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.currentPageColors
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.pageLanguage
import com.khangtm.pokepoke.collection_host.CollectionCallbacks
import com.khangtm.pokepoke.collection_host.CollectionConfig
import com.khangtm.pokepoke.collection_host.CollectionHostApi

/**
 * The page of the Flutter library over the whole screen (it leaves room for the system bars itself), told the language
 * and the colours of the app. While a card is open system back closes it; otherwise back is the app's (`NavDisplay`).
 */
@Composable
internal fun CollectionScreen(
    hostApi: CollectionHostApi,
    pages: CollectionPageFactory,
    onAction: (CollectionUiAction) -> Unit,
    showBadge: Boolean,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = currentPageColors(darkTheme).toCollection()
    val config = CollectionConfig(pageLanguage(), darkTheme, colors, showBadge = showBadge)
    val currentOnAction by rememberUpdatedState(onAction)
    val callbacks = remember {
        object : CollectionCallbacks {
            override fun onClose() = currentOnAction(CollectionUiAction.Close)

            override fun onScreenViewed(screen: String) = currentOnAction(CollectionUiAction.ScreenViewed(screen))
        }
    }
    // The engine outlives an Activity: it gets the application context, the view gets the Activity's.
    val applicationContext = LocalContext.current.applicationContext
    val page = retain { RetainedCollectionPage(pages.open(applicationContext, hostApi, config, callbacks)) }.page
    // A recreated screen has new callbacks, and maybe another language or theme.
    SideEffect { page.update(config, callbacks) }
    val canGoBack by page.canGoBack.collectAsState()
    BackHandler(enabled = canGoBack) { page.back() }
    key(page) { AndroidView(factory = page::createView, modifier = modifier.fillMaxSize()) }
}
