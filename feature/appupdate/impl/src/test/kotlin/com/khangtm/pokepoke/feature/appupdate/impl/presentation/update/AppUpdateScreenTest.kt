package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppUpdateScreenTest {

    private val actions = mutableListOf<AppUpdateUiAction>()
    private val opened = mutableListOf<String>()

    private fun string(id: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun androidx.compose.ui.test.ComposeUiTest.show(state: AppUpdateUiState) = setContent {
        PokeTheme {
            AppUpdateScreen(state, onAction = { actions += it }, onUpdate = { opened += it }) { Text("app content") }
        }
    }

    @Test
    fun `up to date shows only the app`() = runComposeUiTest {
        show(AppUpdateUiState())

        onNodeWithText("app content").assertIsDisplayed()
        onAllNodesWithText(string(R.string.app_update_available)).assertCountEquals(0)
    }

    @Test
    fun `the banner keeps the app usable and can be updated from or dismissed`() = runComposeUiTest {
        show(AppUpdateSamples.banner)

        onNodeWithText("app content").assertIsDisplayed()
        onNodeWithText(string(R.string.app_update_available)).assertIsDisplayed()
        onNodeWithText(string(R.string.app_update_button)).performClick()
        onNodeWithContentDescription(string(R.string.app_update_dismiss)).performClick()

        assertEquals(listOf(AppUpdateSamples.banner.updateUrl), opened)
        assertEquals(listOf<AppUpdateUiAction>(AppUpdateUiAction.DismissBanner), actions)
    }

    @Test
    fun `a required update replaces the app and opens the store`() = runComposeUiTest {
        show(AppUpdateSamples.required)

        onAllNodesWithText("app content").assertCountEquals(0)
        onNodeWithText(string(R.string.app_update_required_title)).assertIsDisplayed()
        onNodeWithText(string(R.string.app_update_button)).performClick()

        assertEquals(listOf(AppUpdateSamples.required.updateUrl), opened)
    }

    @Test
    fun `without a URL there is only the message`() = runComposeUiTest {
        show(AppUpdateSamples.requiredWithoutUrl)

        onNodeWithText(string(R.string.app_update_required_message)).assertIsDisplayed()
        onAllNodesWithText(string(R.string.app_update_button)).assertCountEquals(0)
    }

    @Test
    fun `previews provide every sample state`() {
        assertEquals(4, AppUpdateStateProvider().values.toList().size)
    }
}
