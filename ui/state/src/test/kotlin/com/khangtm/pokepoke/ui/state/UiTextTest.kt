package com.khangtm.pokepoke.ui.state

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.ui.state.test.R as TestR
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UiTextTest {

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id, *args)

    // ---- UiText ----

    @Test
    fun `asString resolves Raw as it is`() = runComposeUiTest {
        setContent { Text(UiText.Raw("From server").asString()) }
        onNodeWithText("From server").assertIsDisplayed()
    }

    @Test
    fun `asString resolves Res with args`() = runComposeUiTest {
        setContent { Text(UiText.Res(R.string.ui_error_server_message, listOf(500)).asString()) }
        onNodeWithText(string(R.string.ui_error_server_message, 500)).assertIsDisplayed()
    }

    @Test
    fun `asString resolves a UiText arg inside Res`() = runComposeUiTest {
        setContent {
            Text(UiText.Res(TestR.string.test_greeting, listOf(UiText.Raw("Pikachu"))).asString())
        }
        onNodeWithText("Hello, Pikachu!").assertIsDisplayed()
    }
}
