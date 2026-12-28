package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import com.khangtm.pokepoke.collection_host.CollectionConfig
import com.khangtm.pokepoke.collection_host.CollectionHostApi
import com.khangtm.pokepoke.collection_host.CollectionHostResponse
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CollectionScreenTest {

    private val actions = mutableListOf<CollectionUiAction>()
    private val pages = mutableListOf<FakeCollectionPage>()
    private val factory = CollectionPageFactory { _, _, config, callbacks ->
        FakeCollectionPage(config, callbacks).also { pages += it }
    }
    private val hostApi = object : CollectionHostApi {
        override suspend fun send(method: String, path: String, body: String?) = CollectionHostResponse(200, "{}")
    }

    @Test
    fun `one page is opened and told the language and the theme, again when they change`() =
        runAndroidComposeUiTest<ComponentActivity> {
            var dark by mutableStateOf(true)
            setContent {
                PokeTheme(dark) { CollectionScreen(CollectionUiState(), hostApi, factory, actions::add, showBadge = false, darkTheme = dark) }
            }
            waitForIdle()
            assertEquals(CollectionConfig("en", darkTheme = true, themeId = null, showBadge = false), pages.single().config)

            dark = false
            waitForIdle()

            assertEquals(CollectionConfig("en", darkTheme = false, themeId = null, showBadge = false), pages.single().config)
        }

    @Test
    fun `the page gets the theme of the state, and each new one`() = runAndroidComposeUiTest<ComponentActivity> {
        var state by mutableStateOf(CollectionUiState(themeId = "water"))
        setContent { CollectionScreen(state, hostApi, factory, actions::add, showBadge = false, darkTheme = false) }
        waitForIdle()
        assertEquals("water", pages.single().config.themeId)

        state = CollectionUiState(themeId = null)
        waitForIdle()

        assertEquals(null, pages.single().config.themeId)
    }

    @Test
    fun `the page is told whether to draw its badge`() = runAndroidComposeUiTest<ComponentActivity> {
        var showBadge by mutableStateOf(true)
        setContent { CollectionScreen(CollectionUiState(), hostApi, factory, actions::add, showBadge, darkTheme = false) }
        waitForIdle()
        assertEquals(true, pages.single().config.showBadge)

        showBadge = false
        waitForIdle()

        assertEquals(false, pages.single().config.showBadge)
    }

    @Test
    @Config(qualifiers = "vi")
    fun `the page is told the language of the app`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { CollectionScreen(CollectionUiState(), hostApi, factory, actions::add, showBadge = false, darkTheme = false) }
        waitForIdle()

        assertEquals("vi", pages.single().config.language)
    }

    @Test
    fun `the callbacks of the page reach the ViewModel`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { CollectionScreen(CollectionUiState(), hostApi, factory, actions::add, showBadge = false) }
        waitForIdle()

        pages.single().callbacks.onScreenViewed("collection")
        pages.single().callbacks.onClose()

        assertEquals(listOf(CollectionUiAction.ScreenViewed("collection"), CollectionUiAction.Close), actions)
    }

    @Test
    fun `system back closes an open card, and is left alone otherwise`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent { CollectionScreen(CollectionUiState(), hostApi, factory, actions::add, showBadge = false) }
        waitForIdle()
        val page = pages.single()
        val dispatcher = checkNotNull(activity).onBackPressedDispatcher
        assertEquals(false, dispatcher.hasEnabledCallbacks())

        page.canGoBack.value = true
        waitForIdle()
        runOnUiThread { dispatcher.onBackPressed() }

        assertEquals(1, page.backs)

        page.canGoBack.value = false
        waitForIdle()
        assertEquals(false, dispatcher.hasEnabledCallbacks())
    }

    @Test
    fun `leaving the screen closes the page once`() = runAndroidComposeUiTest<ComponentActivity> {
        var shown by mutableStateOf(true)
        setContent { if (shown) CollectionScreen(CollectionUiState(), hostApi, factory, actions::add, showBadge = false) }
        waitForIdle()
        assertEquals(0, pages.single().closes)

        shown = false
        waitForIdle()

        assertEquals(1, pages.single().closes)
    }
}
