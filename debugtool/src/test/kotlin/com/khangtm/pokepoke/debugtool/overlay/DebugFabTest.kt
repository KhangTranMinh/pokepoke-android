package com.khangtm.pokepoke.debugtool.overlay

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipe
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStore
import com.khangtm.pokepoke.debugtool.R
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DebugFabTest {

    private val store = FakeKeyValueStore("debugtool")
    private var opened = 0
    private var hidden = 0
    private val description =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(R.string.debugtool_fab_description)

    private fun fabTest(block: androidx.compose.ui.test.ComposeUiTest.() -> Unit) = runComposeUiTest {
        setContent { PokeTheme { DebugFab(store, onOpen = { opened++ }, onHide = { hidden++ }) } }
        block()
    }

    @Test
    fun `a tap opens the tool`() = fabTest {
        onNodeWithContentDescription(description).performClick()

        assertEquals(1 to 0, opened to hidden)
    }

    @Test
    fun `a long press hides the button and opens nothing`() = fabTest {
        onNodeWithContentDescription(description).performTouchInput { longClick() }

        assertEquals(0 to 1, opened to hidden)
    }

    @Test
    fun `a drag moves the button to the other side, without opening or hiding`() = fabTest {
        val button = onNodeWithContentDescription(description)
        val before = button.fetchSemanticsNode().boundsInRoot.left

        button.performTouchInput { swipe(center, center.copy(x = center.x - 2000f), durationMillis = 300) }
        waitForIdle()

        assertEquals(0 to 0, opened to hidden)
        assertEquals(true, button.fetchSemanticsNode().boundsInRoot.left < before)
        assertEquals(0, runBlocking { store.observeInt("fab_side_right").first() })
    }
}
