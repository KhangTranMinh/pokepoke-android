package com.khangtm.pokepoke.e2e

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Looper
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.printToString
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.navigation3.runtime.NavKey
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.MainActivity
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.securestorage.api.SecureStorageFactory
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.createImageLoader
import com.khangtm.pokepoke.feature.favourite.api.ObserveIsFavouriteUseCase
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltTestApplication
import java.time.Duration
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities

/**
 * Base of the end-to-end tests of `:app` (docs/tasks.md T22): the real [MainActivity] with every Hilt module of the
 * app, running on Robolectric. Only the network is replaced ([BackendServerRule] for `@BaseUrl`, a failing client for
 * images). Storage, Room, DataStore, Tink and navigation are the production ones.
 */
@OptIn(ExperimentalTestApi::class, DelicateCoilApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class E2eTest {

    private val server = BackendServerRule()
    private val hilt = HiltAndroidRule(this)
    protected val compose: ComposeTestRule = createEmptyComposeRule()

    @get:Rule
    val rules: TestRule = RuleChain.outerRule(server).around(hilt).around(compose)

    @Inject lateinit var keyValueStores: KeyValueStoreFactory
    @Inject lateinit var secureStores: SecureStorageFactory
    @Inject lateinit var observeIsFavourite: ObserveIsFavouriteUseCase

    protected val context: Context get() = ApplicationProvider.getApplicationContext()
    protected var scenario: ActivityScenario<MainActivity>? = null
    protected val requests: List<String> get() = server.requests

    /** The requests with their methods, and the "server side" favourites of the signed-in user. */
    protected val backend: BackendServerRule get() = server

    /**
     * The notification permission is asked once, on the first Home after onboarding (T26): most scenarios are not about it,
     * and the dialog would start an activity in the middle of them, so by default it counts as already asked.
     */
    protected open val pushNotificationPermissionAlreadyAsked: Boolean = true

    @Before
    fun setUpApp() {
        hilt.inject()
        if (pushNotificationPermissionAlreadyAsked) runBlocking { keyValueStores.create("pushnotification").putBoolean("permission_asked", true) }
        setAppLocales("")
        goOnline()
        // Images never reach the network: every request fails at once with a 404.
        SingletonImageLoader.setUnsafe(createImageLoader(context, imageClient))
    }

    @After
    fun closeApp() {
        scenario?.close()
        setAppLocales("")
        SingletonImageLoader.reset()
    }

    /** The language setting is a process-wide singleton in AppCompat: put it back so tests stay independent. */
    protected fun setAppLocales(tags: String) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags))
        }
    }

    /**
     * On a device the system applies the new app language to the configuration and recreates the activity (no
     * `configChanges` for locale); Robolectric does neither, so do both here. The back stack lives in the
     * activity-retained component and must survive.
     */
    protected fun applyLanguageLikeTheSystem(tag: String) {
        RuntimeEnvironment.setQualifiers("+$tag")
        checkNotNull(scenario).recreate()
    }

    /** A string of the Vietnamese resources, whatever the current app language is. */
    protected fun viString(id: Int): String {
        val configuration = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag("vi")) }
        return context.createConfigurationContext(configuration).getString(id)
    }

    /** The Details screen is up once its favourite button shows (the sections are below the fold on a small screen). */
    protected fun waitForDetails() = waitForDescription(string(R.string.details_add_favourite))

    /** Robolectric's default network is not validated, so the app would think it is offline. */
    private fun goOnline() {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val capabilities = ShadowNetworkCapabilities.newInstance().apply {
            shadowOf(this).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowOf(this).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
        shadowOf(manager).setNetworkCapabilities(manager.activeNetwork, capabilities)
    }

    /** Opens the app like the launcher (no [uri]) or like a deeplink / push (cold start). */
    protected fun launch(uri: String? = null) {
        val intent = Intent(context, MainActivity::class.java).apply { uri?.let { data = it.toUri() } }
        scenario = ActivityScenario.launch(intent)
    }

    /** Opens the app with a ready-made [intent] (what a tap on a notification sends). */
    protected fun launch(intent: Intent) {
        scenario = ActivityScenario.launch(intent)
    }

    /** `<scheme>://<path>` with the scheme of the flavor under test (`pokepoke-dev` for devDebug). */
    protected fun deepLink(path: String): String = "${BuildConfig.DEEPLINK_SCHEME}://$path"

    protected fun appLink(path: String): String = "https://${BuildConfig.DEEPLINK_HOST}/$path"

    protected fun string(id: Int, vararg args: Any): String = context.getString(id, *args)

    /** The back stack of the running activity, bottom first. */
    protected fun backStack(): List<NavKey> {
        var stack: List<NavKey> = emptyList()
        checkNotNull(scenario).onActivity { stack = it.navigator.backStack.toList() }
        return stack
    }

    protected fun markOnboardingSeen() = runBlocking {
        keyValueStores.create("onboarding").putBoolean("completed", true)
    }

    protected fun seedSession(displayName: String = "Ash") = runBlocking {
        secureStores.create("auth").apply {
            put("access_token", "test-access-token")
            put("access_token_expires_at", "2026-12-22T08:15:00Z")
            put("refresh_token", "test-refresh-token")
            put("refresh_token_expires_at", "2027-02-20T08:00:00Z")
            put("email", "ash@example.com")
            put("display_name", displayName)
            put("logged_in_at", "1700000000000")
            put("user_id", "0190d0f2-aaaa")
        }
    }

    protected fun waitForText(text: String, timeoutMillis: Long = TIMEOUT) =
        waitFor("text \"$text\"", timeoutMillis) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    protected fun waitForDescription(text: String, timeoutMillis: Long = TIMEOUT) =
        waitFor("description \"$text\"", timeoutMillis) {
            compose.onAllNodesWithContentDescription(text).fetchSemanticsNodes().isNotEmpty()
        }

    /**
     * Fails with the semantics tree and the requests so far, which is what is needed to see why a screen did not show,
     * plus the threads and the main looper queue for a hang that leaves no request (T33).
     */
    protected fun waitFor(what: String, condition: () -> Boolean) = waitFor(what, TIMEOUT, condition)

    private fun waitFor(what: String, timeoutMillis: Long, condition: () -> Boolean) {
        try {
            compose.waitUntil(timeoutMillis, condition)
        } catch (e: ComposeTimeoutException) {
            val tree = runCatching { compose.onRoot().printToString(maxDepth = 12) }.getOrDefault("<no root>")
            val state = "${threadDump()}\n${mainLooperDump()}" // before backStack(), which runs the main looper
            throw AssertionError("Waited for $what. Requests: $requests. Back stack: ${backStack()}\n$tree\n$state", e)
        }
    }

    private fun threadDump(): String = Thread.getAllStackTraces().entries.joinToString("\n") { (thread, stack) ->
        "\"${thread.name}\" ${thread.state}\n" + stack.joinToString("") { "    at $it\n" }
    }

    private fun mainLooperDump(): String = buildString { Looper.getMainLooper().dump({ appendLine(it) }, "main looper: ") }

    /**
     * Scrolls the (only) scrollable list to the row with [text], then returns it. The test screen is tiny (Robolectric's
     * default 320 x 470 px), and a lazy list composes only the rows in view, so a row near the fold exists only by
     * chance of the layout: a taller row above it (T25c added the e-mail) made "Sign out" disappear for good.
     */
    protected fun scrollToText(text: String): SemanticsNodeInteraction {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
        return text(text)
    }

    /**
     * Logout is more than the screen shows: the session goes first (the tabs already show "signed out"), then the cleaners
     * run, then the Me tab resets its own stack. A test that moves on at the first sign would race with that reset, so wait
     * until the favourite the test added ([pokemonId]) is gone from the device and the main thread has finished its work.
     *
     * The logout runs on `Dispatchers.Main` and continues there after each storage step, and this condition asks only the
     * use case, so it has to run the main looper itself: nothing else does while it waits.
     */
    protected fun waitForLogoutToFinish(pokemonId: Int) {
        waitFor("the favourites to be removed from the device", TIMEOUT) {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking { (observeIsFavourite(pokemonId).first() as? AppResult.Success)?.value != true }
        }
        settle()
    }

    /**
     * The cleaners after the one a test looks at, and the reset of the tab, continue on the main thread after storage
     * work on other threads: give both some real time, or the reset lands in the middle of the next step.
     */
    protected fun settle() = repeat(SETTLE_FRAMES) {
        runMainLooper()
        Thread.sleep(SETTLE_PAUSE_MILLIS)
    }

    /** Read beside Room, which may not have created the table yet: then nothing is queued. */
    protected fun queued(): List<String> {
        if (!context.getDatabasePath("analytics.db").exists()) return emptyList()
        return context.openOrCreateDatabase("analytics.db", 0, null).use { db ->
            val created = db.rawQuery("SELECT 1 FROM sqlite_master WHERE name = 'queued_event'", null).use { it.moveToFirst() }
            if (!created) return@use emptyList()
            db.rawQuery("SELECT name, properties FROM queued_event ORDER BY rowid", null).use { cursor ->
                generateSequence { if (cursor.moveToNext()) cursor.getString(0) + " " + cursor.getString(1) else null }.toList()
            }
        }
    }

    protected fun screen(name: String) = """screen_viewed {"screen":"$name"}"""

    protected fun waitForQueue(vararg expected: String) = waitFor("the queue ${expected.toList()}, is ${queued()}") {
        shadowOf(Looper.getMainLooper()).idle()
        queued() == expected.toList()
    }

    /**
     * For a wait on something that shows nothing (a request, a saved value): lets the composition, its snapshot
     * notifications and the main looper finish their work. `waitUntil` with a condition that only reads can sit on work
     * that is never run until the timeout.
     */
    protected fun runMainLooper() {
        compose.waitForIdle()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(FRAME_MILLIS))
    }

    protected fun text(text: String): SemanticsNodeInteraction = compose.onNodeWithText(text)

    protected fun firstText(text: String): SemanticsNodeInteraction = compose.onAllNodesWithText(text).onFirst()

    protected fun description(text: String): SemanticsNodeInteraction = compose.onNodeWithContentDescription(text)

    protected fun tab(labelRes: Int): SemanticsNodeInteraction = text(string(labelRes))

    /** On the Login screen: "Continue with Google" (the fake token source answers at once, MockWebServer signs in). */
    protected fun signIn() {
        waitForText(string(R.string.auth_continue_with_google))
        text(string(R.string.auth_continue_with_google)).performClick()
    }

    protected companion object {
        const val TIMEOUT = 15_000L
        private const val FRAME_MILLIS = 16L
        private const val SETTLE_FRAMES = 50
        private const val SETTLE_PAUSE_MILLIS = 10L

        private val imageClient: OkHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(404)
                    .message("offline in tests")
                    .body("".toResponseBody())
                    .build()
            }
            .build()
    }
}
