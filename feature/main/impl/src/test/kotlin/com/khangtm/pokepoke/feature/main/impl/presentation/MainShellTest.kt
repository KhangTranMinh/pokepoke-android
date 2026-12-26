package com.khangtm.pokepoke.feature.main.impl.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MainShellTest {

    private fun string(id: Int): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id)

    @Test
    fun `shows every tab and the content`() = runComposeUiTest {
        setContent { PokeTheme { ShellWithContent(FakeNavigator(listOf(HomeKey))) } }

        listOf(R.string.home_tab, R.string.favourite_tab, R.string.profile_tab).forEach {
            onNodeWithText(string(it)).assertIsDisplayed()
        }
        onNodeWithText(CONTENT_TEXT).assertIsDisplayed()
    }

    @Test
    fun `selected tab is the one of the first key in the back stack`() = runComposeUiTest {
        setContent { PokeTheme { ShellWithContent(FakeNavigator(listOf(FavouriteKey, DetailKey))) } }

        onNodeWithText(string(R.string.favourite_tab)).assertIsSelected()
        onNodeWithText(string(R.string.home_tab)).assertIsNotSelected()
        onNodeWithText(string(R.string.profile_tab)).assertIsNotSelected()
    }

    @Test
    fun `selecting a tab resets the back stack to that tab`() = runComposeUiTest {
        val navigator = FakeNavigator(listOf(HomeKey))
        setContent { PokeTheme { ShellWithContent(navigator) } }

        onNodeWithText(string(R.string.profile_tab)).performClick()

        assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(ProfileKey))), navigator.requests)
        onNodeWithText(string(R.string.profile_tab)).assertIsSelected()
    }

    @Test
    fun `selecting the current tab resets to its root`() = runComposeUiTest {
        val navigator = FakeNavigator(listOf(HomeKey, DetailKey))
        setContent { PokeTheme { ShellWithContent(navigator) } }

        onNodeWithText(string(R.string.home_tab)).performClick()

        assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(HomeKey))), navigator.requests)
    }

    @Test
    fun `tabs are hidden while the top key is full screen`() = runComposeUiTest {
        setContent { PokeTheme { ShellWithContent(FakeNavigator(listOf(HomeKey, FullScreenKey))) } }

        listOf(R.string.home_tab, R.string.favourite_tab, R.string.profile_tab).forEach {
            onAllNodesWithText(string(it)).assertCountEquals(0)
        }
        onNodeWithText(CONTENT_TEXT).assertIsDisplayed()
    }

    @Test
    fun `tabs are hidden when the root key is not a destination`() = runComposeUiTest {
        setContent { PokeTheme { ShellWithContent(FakeNavigator(listOf(FullScreenKey))) } }

        onAllNodesWithText(string(R.string.home_tab)).assertCountEquals(0)
        onNodeWithText(CONTENT_TEXT).assertIsDisplayed()
    }

    @Test
    fun `tabs come back when the full screen key is popped`() = runComposeUiTest {
        val navigator = FakeNavigator(listOf(HomeKey, FullScreenKey))
        setContent { PokeTheme { ShellWithContent(navigator) } }
        onAllNodesWithText(string(R.string.home_tab)).assertCountEquals(0)

        runOnIdle { navigator.goBack() }

        onNodeWithText(string(R.string.home_tab)).assertIsDisplayed()
    }

    @Test
    fun `an empty destination set shows only the content`() = runComposeUiTest {
        setContent { PokeTheme { MainShell(FakeNavigator(listOf(HomeKey)), emptySet()) { Text(CONTENT_TEXT) } } }

        onNodeWithText(CONTENT_TEXT).assertIsDisplayed()
    }

    @Test
    fun `effects are told whether the navigation bar is visible`() = runComposeUiTest {
        val seen = mutableListOf<Boolean>()
        val effect = object : ShellEffect {
            @Composable
            override fun Content(isNavigationBarVisible: Boolean) {
                seen += isNavigationBarVisible
            }
        }
        val navigator = FakeNavigator(listOf(FullScreenKey))
        setContent {
            PokeTheme { MainShell(navigator, testDestinations, setOf(effect)) { Text(CONTENT_TEXT) } }
        }
        runOnIdle { assertEquals(listOf(false), seen.distinct()) }

        runOnIdle { navigator.execute(NavRequest.ResetTo(listOf(HomeKey))) }

        runOnIdle { assertEquals(true, seen.last()) }
    }

    private val fourTabs = listOf(R.string.home_tab, R.string.explore_tab, R.string.favourite_tab, R.string.profile_tab)

    @Test
    fun `shows a tab that is visible, between Home and Favourites`() = runComposeUiTest {
        setContent {
            PokeTheme { ShellWithContent(FakeNavigator(listOf(HomeKey)), destinations = destinationsWithExplore()) }
        }

        val positions = fourTabs.map { onNodeWithText(string(it)).assertIsDisplayed().getUnclippedBoundsInRoot().left }
        assertEquals(positions.sortedBy { it.value }, positions)
    }

    @Test
    fun `a hidden tab is not shown and appears when it becomes visible`() = runComposeUiTest {
        val visible = MutableStateFlow(false)
        setContent {
            PokeTheme {
                ShellWithContent(FakeNavigator(listOf(HomeKey)), destinations = destinationsWithExplore(visible))
            }
        }
        onAllNodesWithText(string(R.string.explore_tab)).assertCountEquals(0)
        onNodeWithText(string(R.string.home_tab)).assertIsSelected()

        runOnIdle { visible.value = true }

        onNodeWithText(string(R.string.explore_tab)).assertIsDisplayed()
    }

    @Test
    fun `no tab is drawn until every destination has answered`() = runComposeUiTest {
        val visible = MutableSharedFlow<Boolean>(replay = 1)
        val navigator = FakeNavigator(listOf(ExploreKey))
        setContent { PokeTheme { ShellWithContent(navigator, destinations = destinationsWithExplore(visible)) } }

        fourTabs.forEach { onAllNodesWithText(string(it)).assertCountEquals(0) }
        onNodeWithText(CONTENT_TEXT).assertIsDisplayed()
        assertEquals(emptyList<NavRequest>(), navigator.requests)

        runOnIdle { visible.tryEmit(true) }

        onNodeWithText(string(R.string.explore_tab)).assertIsSelected()
        assertEquals(emptyList<NavRequest>(), navigator.requests)
    }

    @Test
    fun `standing on a tab that hides goes to Home`() = runComposeUiTest {
        val visible = MutableStateFlow(true)
        val navigator = FakeNavigator(listOf(ExploreKey))
        setContent { PokeTheme { ShellWithContent(navigator, destinations = destinationsWithExplore(visible)) } }
        onNodeWithText(string(R.string.explore_tab)).assertIsSelected()

        runOnIdle { visible.value = false }

        runOnIdle { assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(HomeKey))), navigator.requests) }
        onNodeWithText(string(R.string.home_tab)).assertIsSelected()
        onAllNodesWithText(string(R.string.explore_tab)).assertCountEquals(0)
    }

    @Test
    fun `a screen above a hidden tab stays until the user goes back to the tab`() = runComposeUiTest {
        val navigator = FakeNavigator(listOf(ExploreKey, FullScreenKey))
        setContent {
            PokeTheme { ShellWithContent(navigator, destinations = destinationsWithExplore(flowOf(false))) }
        }
        runOnIdle { assertEquals(emptyList<NavRequest>(), navigator.requests) }

        runOnIdle { navigator.goBack() }

        runOnIdle { assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(HomeKey))), navigator.requests) }
    }

    @Test
    fun `an overlay sits in the bottom end corner above the bar, and the content gets its height`() = runComposeUiTest {
        var padding = 0.dp
        val overlay = TestOverlay()
        setContent {
            PokeTheme {
                ShellWithContent(FakeNavigator(listOf(HomeKey)), overlays = setOf(overlay)) { padding = it }
            }
        }

        val button = onNodeWithText(OVERLAY_TEXT).getUnclippedBoundsInRoot()
        val tab = onNodeWithText(string(R.string.profile_tab)).getUnclippedBoundsInRoot()
        val root = onRoot().getUnclippedBoundsInRoot()
        assertTrue("above the bar", button.bottom < tab.top)
        assertTrue("at the end", button.right > root.right - 48.dp)
        runOnIdle {
            assertEquals(72f, padding.value, 1f)
            assertEquals(true, overlay.told.last())
        }
    }

    @Test
    @Config(qualifiers = ScreenshotDevices.TABLET)
    fun `on a wide window the overlay is beside the rail, at the bottom`() = runComposeUiTest {
        setContent {
            PokeTheme { ShellWithContent(FakeNavigator(listOf(HomeKey)), overlays = setOf(TestOverlay())) }
        }

        val button = onNodeWithText(OVERLAY_TEXT).getUnclippedBoundsInRoot()
        val tab = onNodeWithText(string(R.string.profile_tab)).getUnclippedBoundsInRoot()
        val root = onRoot().getUnclippedBoundsInRoot()
        assertTrue("beside the rail", button.left > tab.right)
        assertTrue("at the bottom", button.bottom > root.bottom - 48.dp)
    }

    @Test
    fun `an overlay that draws nothing leaves the content no padding`() = runComposeUiTest {
        var padding = 0.dp
        val enabled = mutableStateOf(false)
        setContent {
            PokeTheme {
                ShellWithContent(FakeNavigator(listOf(HomeKey)), overlays = setOf(TestOverlay(enabled))) { padding = it }
            }
        }
        runOnIdle { assertEquals(0.dp, padding) }

        runOnIdle { enabled.value = true }
        runOnIdle { assertTrue(padding > 0.dp) }

        runOnIdle { enabled.value = false }
        runOnIdle { assertEquals(0.dp, padding) }
    }
}
