package com.khangtm.pokepoke.e2e

import android.content.Intent
import android.os.Bundle
import android.os.Looper
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.core.net.toUri
import androidx.navigation3.runtime.NavKey
import androidx.test.platform.app.InstrumentationRegistry
import com.khangtm.pokepoke.MainActivity
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/**
 * The Explore tab in the whole app (docs/tasks.md T40a). This test adds a fake card (quiz flag, sign in required, ahead
 * of the real ones) with its screen; nothing of it is in the app. Its texts are borrowed strings.
 */
@HiltAndroidTest
class ExploreE2eTest : E2eTest() {

    private data object FakeQuizKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
        override val feature = AppFeature.QUIZ
    }

    @Module
    @InstallIn(SingletonComponent::class)
    object FakeCardModule {

        @Provides
        @IntoSet
        fun card(): ExploreCard = ExploreCard(
            id = "fake",
            order = 1,
            title = R.string.credit_title,
            description = R.string.credit_your_balance,
            actionLabel = R.string.ui_retry,
            illustration = com.khangtm.pokepoke.ui.designsystem.R.drawable.ic_catching_pokemon,
            target = FakeQuizKey,
        )

        @Provides
        @IntoSet
        fun screen(): EntryProviderInstaller = EntryProviderInstaller { scope ->
            scope.entry<FakeQuizKey> { Text(TARGET_TEXT) }
        }
    }

    private fun saveQuizFlag(enabled: Boolean) = runBlocking {
        keyValueStores.create("feature_flags").putBoolean("quiz", enabled)
    }

    private fun openExplore() {
        markOnboardingSeen()
        saveQuizFlag(true)
        backend.features = mapOf("quiz" to true)
        launch(deepLink("explore"))
        waitForText(string(R.string.ui_retry))
    }

    /** The "click" of the card, to be run on the main thread. */
    private fun cardClick(): () -> Boolean = checkNotNull(
        text(string(R.string.ui_retry)).fetchSemanticsNode().config[SemanticsActions.OnClick].action,
    )

    private fun tapCard() {
        val click = cardClick()
        checkNotNull(scenario).onActivity { click() }
    }

    private fun waitForStack(vararg keys: NavKey) = waitFor("the back stack ${keys.toList()}") {
        shadowOf(Looper.getMainLooper()).idle()
        backStack() == keys.toList()
    }

    private fun tabNode(labelRes: Int) = compose.onNode(hasText(string(labelRes)) and isSelectable())

    @Test
    fun `signed out the tab opens with its card and calls no API but the config and the flags`() {
        openExplore()
        // The session is read after the cards: the sign-in line can come a moment later.
        waitForText(string(R.string.explore_login_required))

        tabNode(R.string.explore_tab).assertExists()
        // Part of the card, which is one node.
        compose.onNode(hasText(string(R.string.ui_retry)) and hasText(string(R.string.explore_login_required))).assertExists()
        assertEquals(listOf<NavKey>(ExploreNavKey), backStack())
        val others = requests.filterNot { it.startsWith("/v1/app-config") || it.startsWith("/v1/features") }
        assertEquals(emptyList<String>(), others)
    }

    @Test
    fun `a card tapped while signed out goes to Login, then straight to the screen`() {
        openExplore()

        tapCard()
        waitForStack(ExploreNavKey, LoginNavKey(pending = NavRequest.Push(FakeQuizKey)))
        signIn()

        waitForText(TARGET_TEXT)
        assertEquals(listOf(ExploreNavKey, FakeQuizKey), backStack())
    }

    @Test
    fun `skipping the login returns to Explore`() {
        openExplore()
        tapCard()
        waitForText(string(R.string.auth_continue_with_google))

        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }

        waitForStack(ExploreNavKey)
        waitForText(string(R.string.ui_retry))
    }

    @Test
    fun `a double tap opens one screen`() {
        seedSession()
        openExplore()
        val click = cardClick()

        checkNotNull(scenario).onActivity {
            click()
            click()
        }

        waitForText(TARGET_TEXT)
        compose.waitForIdle()
        assertEquals(listOf(ExploreNavKey, FakeQuizKey), backStack())
    }

    @Test
    fun `the tab sits on Home, and when the flag turns off while on it the app goes Home and hides it`() {
        openExplore()

        saveQuizFlag(false)

        waitForStack(HomeNavKey)
        waitForText("Bulbasaur")
        assertEquals(0, compose.onAllNodesWithText(string(R.string.explore_tab)).fetchSemanticsNodes().size)

        saveQuizFlag(true)
        waitFor("the tab to come back") {
            compose.onAllNodesWithText(string(R.string.explore_tab)).fetchSemanticsNodes().isNotEmpty()
        }
        tabNode(R.string.explore_tab).performClick()
        waitForStack(ExploreNavKey)
    }

    /** The stack is only in memory: after the process died the app starts on Home, and the old link is not replayed. */
    @Test
    fun `restored after process death the app starts on Home without opening the link again`() {
        openExplore()
        val saved = Bundle()
        checkNotNull(scenario).onActivity {
            InstrumentationRegistry.getInstrumentation().callActivityOnSaveInstanceState(it, saved)
        }
        scenario?.close()
        scenario = null

        val intent = Intent(context, MainActivity::class.java).apply { data = deepLink("explore").toUri() }
        val restored = Robolectric.buildActivity(MainActivity::class.java, intent).setup(saved)
        try {
            waitForText("Bulbasaur")

            assertEquals(listOf<NavKey>(HomeNavKey), restored.get().navigator.backStack.toList())
            assertNotNull(tabNode(R.string.explore_tab).fetchSemanticsNode())
        } finally {
            restored.close()
        }
    }

    private companion object {
        const val TARGET_TEXT = "fake quiz screen"
    }
}
