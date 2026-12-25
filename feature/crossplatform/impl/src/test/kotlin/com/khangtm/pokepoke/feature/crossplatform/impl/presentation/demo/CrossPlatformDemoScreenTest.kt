package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The library's page inside the screen of the app. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CrossPlatformDemoScreenTest {

    private val actions = mutableListOf<CrossPlatformDemoUiAction>()
    private val hostApi = RecordingHostApi()

    @Before
    fun setUp() = blockImages()

    @Test
    fun `the page reports its screen, calls through HostApi and closes`() = runComposeUiTest {
        setContent {
            PokeTheme { CrossPlatformDemoScreen(CrossPlatformDemoUiState(), hostApi, actions::add, darkTheme = true) }
        }

        onNodeWithText("Theme: dark").assertIsDisplayed()
        onNodeWithText("Language: English").assertIsDisplayed()
        onNodeWithText("Call v1/features").performClick()
        onNodeWithText("Status: 200").assertIsDisplayed()
        onNodeWithText("Close").performClick()
        waitForIdle()

        assertEquals(listOf("GET v1/features"), hostApi.requests)
        assertEquals(
            listOf(CrossPlatformDemoUiAction.ScreenViewed("rewards"), CrossPlatformDemoUiAction.Close),
            actions,
        )
    }

    @Test
    @Config(qualifiers = "vi")
    fun `the page is told the language of the app`() = runComposeUiTest {
        setContent {
            PokeTheme { CrossPlatformDemoScreen(CrossPlatformDemoUiState(), hostApi, actions::add, darkTheme = false) }
        }

        onNodeWithText("Ngôn ngữ: Tiếng Việt").assertIsDisplayed()
        onNodeWithText("Giao diện: sáng").assertIsDisplayed()
    }
}
