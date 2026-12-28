package com.khangtm.pokepoke.ui.designsystem.component.image

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaCardTest {

    // ---- MediaCard ----

    @Test
    fun `MediaCard shows texts, click and action work independently`() = runComposeUiTest {
        var clicks = 0
        var actions = 0
        setContent {
            PokeTheme {
                MediaCard(
                    title = "Bulbasaur",
                    overline = "#001",
                    imageUrl = null,
                    onClick = { clicks++ },
                    action = { PokeTextButtonForTest { actions++ } },
                )
            }
        }

        onNodeWithText("#001").assertIsDisplayed()
        onNodeWithText("Bulbasaur").performClick()
        assertEquals(1, clicks)
        onNodeWithText("action").performClick()
        assertEquals(1, actions)
    }
}

@androidx.compose.runtime.Composable
private fun PokeTextButtonForTest(onClick: () -> Unit) {
    com.khangtm.pokepoke.ui.designsystem.component.PokeTextButton(text = "action", onClick = onClick)
}
