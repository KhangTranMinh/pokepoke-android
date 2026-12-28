package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavKey
import androidx.test.platform.app.InstrumentationRegistry
import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsStarter
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * The card collection in the whole app (docs/tasks.md T48), with a fake page in place of the Flutter one: everything the
 * app does around the page, not the page itself.
 */
@HiltAndroidTest
class CollectionE2eTest : E2eTest() {

    @Inject internal lateinit var pages: FakeCollectionPages
    @Inject lateinit var starter: AnalyticsStarter

    private val collectionStack = listOf(ExploreNavKey, CollectionNavKey)

    private fun start(path: String, signedIn: Boolean = true, collection: Boolean = true, tracking: Boolean = false) {
        markOnboardingSeen()
        if (signedIn) seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save them.
        val flags = mapOf("collection" to collection, "quiz" to true, "event_tracking" to tracking)
        runBlocking {
            flags.forEach { (flag, enabled) -> keyValueStores.create("feature_flags").putBoolean(flag, enabled) }
        }
        backend.features = flags
        launch(deepLink(path))
    }

    private fun waitForStack(vararg keys: NavKey) = waitFor("the back stack ${keys.toList()}") {
        runMainLooper()
        backStack() == keys.toList()
    }

    private fun waitForPage(count: Int = 1): FakeCollectionPage {
        waitFor("page number $count") {
            runMainLooper()
            pages.opened.size == count
        }
        return pages.opened.last()
    }

    private fun onMain(block: () -> Unit) {
        checkNotNull(scenario).onActivity { block() }
    }

    private fun systemBack() {
        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }
    }

    /** As the page does: from the main thread, without waiting there for the answer. */
    private fun FakeCollectionPage.load(): Deferred<Result<String?>> =
        CoroutineScope(Dispatchers.IO).async { runCatching { hostApi.send("GET", "v1/me/rewards", null).body } }

    private fun <T> Deferred<T>.result(): T {
        waitFor("the answer to the page") {
            runMainLooper()
            isCompleted
        }
        return runBlocking { await() }
    }

    @Test
    fun `the card opens one page on a double tap, and Back returns to Explore and closes it`() {
        start("explore")
        val open = string(R.string.collection_card_title)
        waitForText(open)
        val click = checkNotNull(text(open).fetchSemanticsNode().config[SemanticsActions.OnClick].action)

        onMain {
            click()
            click()
        }

        val page = waitForPage()
        assertEquals(collectionStack, backStack())
        assertEquals(0, page.closes)
        // The badge for testers, as the flavor says (T73).
        assertEquals(BuildConfig.PAGE_BADGE_ENABLED, page.config.showBadge)

        systemBack()

        waitForStack(ExploreNavKey)
        waitFor("the page to be closed") {
            runMainLooper()
            page.closes == 1
        }
        assertEquals(1, pages.opened.size)
    }

    @Test
    fun `the deeplink opens the collection, whose request goes through the app`() {
        start("collection")
        val page = waitForPage()
        assertEquals(collectionStack, backStack())

        val body = page.load().result().getOrThrow()

        check(body.orEmpty().contains("\"Charizard\"")) { body.orEmpty() }
        assertEquals(1, backend.calls.count { it == "GET /v1/me/rewards" })
    }

    @Test
    fun `an open card takes system back first`() {
        start("collection")
        val page = waitForPage()
        onMain { page.canGoBack.value = true }
        compose.waitForIdle()

        systemBack()

        assertEquals(1, page.backs)
        assertEquals(collectionStack, backStack())
        compose.waitForIdle()

        systemBack()

        waitForStack(ExploreNavKey)
        assertEquals(1, page.backs)
    }

    @Test
    fun `the close button of the page goes back and closes it`() {
        start("collection")
        val page = waitForPage()

        onMain { page.callbacks.onClose() }

        waitForStack(ExploreNavKey)
        waitFor("the page to be closed") {
            runMainLooper()
            page.closes == 1
        }
    }

    @Test
    fun `recreating the activity keeps the same page`() {
        start("collection")
        val page = waitForPage()

        applyLanguageLikeTheSystem("vi")

        waitFor("the new language") {
            runMainLooper()
            page.config.language == "vi"
        }
        assertEquals(1, pages.opened.size)
        assertEquals(0, page.closes)
        assertEquals(collectionStack, backStack())
    }

    @Test
    fun `signed out, the deeplink asks to sign in first and then shows the collection`() {
        start("collection", signedIn = false)
        waitForStack(ExploreNavKey, LoginNavKey(pending = NavRequest.ResetTo(collectionStack)))
        assertEquals(0, pages.opened.size)

        signIn()

        waitForPage()
        assertEquals(collectionStack, backStack())
    }

    @Test
    fun `with the flag off there is no card and the deeplink ends on Home`() {
        start("collection", collection = false)

        waitForText("Bulbasaur")
        waitFor("the paused notice") {
            shadowOf(Looper.getMainLooper()).idle()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())

        tab(R.string.explore_tab).performClick()
        waitForText(string(R.string.quiz_card_title))
        assertEquals(false, runCatching { text(string(R.string.collection_card_title)).assertExists() }.isSuccess)
        assertEquals(0, pages.opened.size)
    }

    @Test
    fun `a session that ends on a request closes the page, and signing in opens a new one`() {
        start("collection")
        val page = waitForPage()
        backend.collectionUnauthorizedOnce = "unauthorized"

        page.load()

        waitForStack(ExploreNavKey, LoginNavKey(pending = NavRequest.Push(CollectionNavKey)))
        waitFor("the page to be closed") {
            runMainLooper()
            page.closes == 1
        }
        signIn()
        waitForPage(count = 2)
        assertEquals(collectionStack, backStack())
    }

    @Test
    fun `the screen is recorded once, under the name the page gives`() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { starter.start() }
        start("collection", tracking = true)
        val page = waitForPage()

        onMain { page.callbacks.onScreenViewed("collection") }
        onMain { page.callbacks.onScreenViewed("collection") }

        waitForQueue("app_opened {}", screen("collection"))
    }
}
