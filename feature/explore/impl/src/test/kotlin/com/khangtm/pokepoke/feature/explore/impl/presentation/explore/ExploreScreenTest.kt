package com.khangtm.pokepoke.feature.explore.impl.presentation.explore

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class ExploreScreenTest {

    private val actions = mutableListOf<ExploreUiAction>()

    private fun string(id: Int): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id)

    private fun ComposeUiTest.show(state: ExploreUiState) = setContent {
        PokeTheme { ExploreScreen(state, onAction = { actions += it }) }
    }

    @Test
    fun `each card is one button with its texts and the sign in line`() = runComposeUiTest {
        show(ExploreSamples.cards)

        onNodeWithText("Play quiz")
            .assertIsDisplayed()
            .assertHasClickAction()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assert(SemanticsMatcher("reads the whole card") { node ->
                val texts = node.config[SemanticsProperties.Text].map { it.text }
                texts == listOf(
                    "Who's that Pokémon?",
                    "Look at the silhouette, guess the name and earn credits.",
                    "Play quiz",
                    string(R.string.explore_login_required),
                )
            })
        onNodeWithText("Play quiz").performClick()

        assertEquals(listOf<ExploreUiAction>(ExploreUiAction.CardClicked("quiz")), actions)
    }

    @Test
    fun `signed in there is no sign in line`() = runComposeUiTest {
        show(ExploreSamples.cards.copy(showsLoginHint = false))

        assertEquals(0, onAllNodesWithText(string(R.string.explore_login_required), substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `shows progress while loading and a line when there is no card`() = runComposeUiTest {
        val state = androidx.compose.runtime.mutableStateOf(ExploreSamples.loading)
        setContent { PokeTheme { ExploreScreen(state.value, onAction = {}) } }
        onNodeWithContentDescription(string(R.string.ui_loading)).assertIsDisplayed()

        state.value = ExploreSamples.empty

        onNodeWithText(string(R.string.explore_empty)).assertIsDisplayed()
    }
}
