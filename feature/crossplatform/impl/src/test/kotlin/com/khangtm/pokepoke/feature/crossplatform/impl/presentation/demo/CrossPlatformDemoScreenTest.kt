package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.blockImages
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.RecordingHostApi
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
    fun `the page reports its screen, loads through HostApi and closes`() = runComposeUiTest {
        setContent {
            PokeTheme { CrossPlatformDemoScreen(CrossPlatformDemoUiState(), hostApi, actions::add, darkTheme = true) }
        }
        waitForIdle()

        onNodeWithText("Charizard").assertExists()
        onNodeWithContentDescription("Close").performClick()
        waitForIdle()

        // Loaded when shown and again when resumed: the library does both.
        assertEquals(setOf("GET v1/rewards"), hostApi.requests.toSet())
        assertEquals(
            setOf(
                CrossPlatformDemoUiAction.ScreenViewed("rewards"),
                CrossPlatformDemoUiAction.CreditChanged(520),
                CrossPlatformDemoUiAction.Close,
            ),
            actions.toSet(),
        )
        assertEquals(CrossPlatformDemoUiAction.Close, actions.last())
    }

    @Test
    @Config(qualifiers = "vi")
    fun `the page is told the language of the app`() = runComposeUiTest {
        setContent {
            PokeTheme { CrossPlatformDemoScreen(CrossPlatformDemoUiState(), hostApi, actions::add, darkTheme = false) }
        }
        waitForIdle()

        onNodeWithText("Kho quà").assertExists()
    }
}
