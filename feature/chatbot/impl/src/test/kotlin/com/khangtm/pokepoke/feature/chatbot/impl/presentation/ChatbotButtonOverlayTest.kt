package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChatbotButtonOverlayTest {

    private val flag = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true))
    private val navigator = FakeNavigator(listOf(HomeNavKey))
    private val label = ApplicationProvider.getApplicationContext<Context>().getString(R.string.chatbot_open)

    private fun viewModel() = ChatbotButtonViewModel(ObserveFeatureEnabledUseCase { flag }, navigator)

    @Test
    fun `shows with the tabs, opens the chatbot, and hides with the tabs or the keyboard`() =
        runAndroidComposeUiTest<ComponentActivity> {
            var tabs by mutableStateOf(true)
            val viewModel = viewModel()
            setContent { PokeTheme { ChatbotButtonOverlay(tabs, viewModel) } }
            fun count() = onAllNodesWithContentDescription(label).fetchSemanticsNodes().size
            fun keyboard(height: Int) = runOnUiThread {
                val insets = WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, height))
                    .setVisible(WindowInsetsCompat.Type.ime(), height > 0)
                    .build()
                ViewCompat.dispatchApplyWindowInsets(checkNotNull(activity).window.decorView, insets)
            }
            assertEquals(1, count())

            keyboard(600)
            waitForIdle()
            assertEquals(0, count())
            keyboard(0)
            waitForIdle()
            assertEquals(1, count())

            tabs = false
            waitForIdle()
            assertEquals(0, count())
            tabs = true

            onNodeWithContentDescription(label).performClick()

            assertEquals(listOf<NavRequest>(NavRequest.Push(ChatbotNavKey)), navigator.requests)
            waitForIdle()
            // The chatbot is on top now.
            assertEquals(0, count())
        }

    @Test
    fun `draws nothing with the flag off`() = runAndroidComposeUiTest<ComponentActivity> {
        flag.value = AppResult.Success(false)
        val viewModel = viewModel()
        setContent { PokeTheme { ChatbotButtonOverlay(true, viewModel) } }

        assertEquals(0, onAllNodesWithContentDescription(label).fetchSemanticsNodes().size)
    }
}
