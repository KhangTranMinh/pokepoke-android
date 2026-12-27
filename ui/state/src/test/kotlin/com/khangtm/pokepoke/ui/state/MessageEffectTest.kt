package com.khangtm.pokepoke.ui.state

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MessageEffectTest {

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id, *args)

    // ---- MessageEffect ----

    @Test
    fun `MessageEffect shows the snackbar then calls onShown`() = runComposeUiTest {
        val host = SnackbarHostState()
        var shown = 0
        setContent {
            MaterialTheme {
                SnackbarHost(host)
                MessageEffect(
                    message = UiMessage(R.string.ui_error_server_message, listOf(500), id = 1),
                    snackbarHostState = host,
                    onShown = { shown++ },
                )
            }
        }

        onNodeWithText(string(R.string.ui_error_server_message, 500)).assertIsDisplayed()
        assertEquals(0, shown)
        dismissSnackbarWithVirtualClock()
        assertEquals(1, shown)
        assertEquals(1, shown)
    }

    @Test
    fun `MessageEffect does nothing for a null message`() = runComposeUiTest {
        val host = SnackbarHostState()
        var shown = 0
        setContent {
            MaterialTheme {
                SnackbarHost(host)
                MessageEffect(message = null, snackbarHostState = host, onShown = { shown++ })
            }
        }

        waitForIdle()
        assertEquals(0, shown)
        assertEquals(null, host.currentSnackbarData)
    }

    @Test
    fun `MessageEffect shows a new message with a new id`() = runComposeUiTest {
        val host = SnackbarHostState()
        var shown = 0
        var message by mutableStateOf<UiMessage?>(UiMessage(R.string.ui_retry, id = 1))
        setContent {
            MaterialTheme {
                SnackbarHost(host)
                MessageEffect(message = message, snackbarHostState = host, onShown = { shown++ })
            }
        }
        dismissSnackbarWithVirtualClock()
        assertEquals(1, shown)

        message = UiMessage(R.string.ui_loading, id = 2)
        dismissSnackbarWithVirtualClock()
        assertEquals(2, shown)
    }
}

/** Advances the virtual Compose clock past SnackbarDuration.Short (4 s) so tests do not depend on machine speed. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.dismissSnackbarWithVirtualClock() {
    mainClock.autoAdvance = false
    waitForIdle()
    mainClock.advanceTimeBy(6_000)
    waitForIdle()
    mainClock.autoAdvance = true
    waitForIdle()
}
