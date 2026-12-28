package com.khangtm.pokepoke.feature.inapp.impl.presentation

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.test.espresso.Espresso
import com.khangtm.pokepoke.feature.inapp.impl.domain.model.InAppTemplate
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class InAppScreenTest {

    private val actions = mutableListOf<InAppUiAction>()
    private var under = 0

    private fun show(template: InAppTemplate, block: androidx.compose.ui.test.AndroidComposeUiTest<ComponentActivity>.() -> Unit) =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                PokeTheme {
                    androidx.compose.material3.Button(onClick = { under++ }) { Text("Under") }
                    InAppScreen(InAppUiState(previewMessage(template, hasImage = false)), actions::add, PreviewImage)
                }
            }
            block()
        }

    @Test
    fun `a popup shows everything, and its buttons and back report`() = show(InAppTemplate.POPUP) {
        onNodeWithText("Out of credit").assertIsDisplayed()
        onNodeWithText("Play quiz").performClick()
        onNodeWithContentDescription("Close message").performClick()
        Espresso.pressBack()
        waitForIdle()

        assertEquals(listOf(InAppUiAction.Clicked, InAppUiAction.Dismissed, InAppUiAction.Dismissed), actions)
    }

    @Test
    fun `a banner leaves the screen under it usable`() = show(InAppTemplate.BANNER) {
        onNodeWithText("Out of credit").assertIsDisplayed()

        onNodeWithText("Under").performClick()
        onNodeWithText("Play quiz").performClick()

        assertEquals(listOf<InAppUiAction>(InAppUiAction.Clicked), actions)
    }

    @Test
    fun `a message too tall for the screen scrolls to its button`() = runAndroidComposeUiTest<ComponentActivity> {
        val prepared = previewMessage(InAppTemplate.BANNER, hasImage = false)
        val tall = prepared.copy(message = prepared.message.copy(body = "A long line of text. ".repeat(200)))
        setContent { PokeTheme { InAppScreen(InAppUiState(tall), actions::add, PreviewImage) } }

        onNodeWithText("Play quiz").performScrollTo().assertIsDisplayed().performClick()

        assertEquals(listOf<InAppUiAction>(InAppUiAction.Clicked), actions)
    }
}
