package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.navigation3.runtime.NavKey
import androidx.test.platform.app.InstrumentationRegistry
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.featureflag.api.FeatureFlagStarter
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import java.util.concurrent.CompletableFuture
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * Feature flags in the whole app (docs/tasks.md T36), on the credit history (`me/credit`, flag `credit_balance`,
 * signed in). The store names are spelled out: the debug tool writes them without depending on the feature.
 */
@HiltAndroidTest
class FeatureFlagE2eTest : E2eTest() {

    @Inject lateinit var starter: FeatureFlagStarter
    @Inject lateinit var client: OkHttpClient

    private val gatedLink get() = deepLink("me/credit")

    private val gatedText get() = string(R.string.credit_history_title)

    private fun saveFlag(store: String, enabled: Boolean) = runBlocking {
        keyValueStores.create(store).putBoolean(FLAG, enabled)
    }

    private fun savedFlag(): Boolean? = runBlocking { keyValueStores.create("feature_flags").observeBoolean(FLAG).first() }

    private fun openGatedScreen(enabledBy: String = "feature_flags") {
        markOnboardingSeen()
        seedSession()
        saveFlag(enabledBy, true)
        launch(gatedLink)
        waitForText(gatedText)
    }

    /** The gate continues on the main looper after a storage step, and nothing else runs it while the test waits. */
    private fun waitForNotice() = waitFor("the paused notice") {
        shadowOf(Looper.getMainLooper()).idle()
        ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
    }

    /**
     * Calls [url] away from the main thread, as the app does. The first read of a DataStore holds a lock until its caller
     * continues; when that caller is on the main thread and the main thread waits here for a header out of the same
     * store, neither ever ends.
     */
    private fun statusOf(url: String): Int {
        val status = CompletableFuture.supplyAsync {
            client.newCall(Request.Builder().url(url).build()).execute().use { it.code }
        }
        waitFor("the answer of $url") {
            shadowOf(Looper.getMainLooper()).idle()
            status.isDone
        }
        return status.get()
    }

    /** The screen was open: it is left, and the Me tab below it stays. */
    private fun waitForMeWithNotice() {
        waitForNotice()
        assertEquals(listOf<NavKey>(ProfileNavKey), backStack())
    }

    @Test
    fun `a deeplink to a screen whose flag is off ends on Home with a notice`() {
        markOnboardingSeen()
        seedSession()

        launch(gatedLink)

        waitForText("Bulbasaur")
        waitForNotice()
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    /** Flags are per user: nothing is saved yet, so the screen opens only if the app waits for the load after sign in. */
    @Test
    fun `right after sign in the screen waits for the flags of that user`() {
        markOnboardingSeen()
        backend.features = mapOf(FLAG to true)
        launch(gatedLink)

        signIn()

        waitForText(gatedText)
        assertEquals(listOf(ProfileNavKey, CreditHistoryNavKey), backStack())
        assertEquals(true, savedFlag())
    }

    @Test
    fun `a saved flag opens the screen offline from the server`() {
        openGatedScreen()

        assertEquals(listOf(ProfileNavKey, CreditHistoryNavKey), backStack())
    }

    @Test
    fun `a flag forced on by the debug tool opens the screen, and turning it off leaves it`() {
        openGatedScreen(enabledBy = "feature_flag_overrides")

        saveFlag("feature_flag_overrides", false)

        waitForMeWithNotice()
    }

    /** `credit_balance` blocks no API itself; the answer of any API naming it must still turn it off. */
    @Test
    fun `403 feature_disabled turns the flag off and leaves the screen`() {
        openGatedScreen()
        backend.disabledApi = FLAG

        val url = BackendServerRule.baseUrl + "v1/quizzes/random"
        assertEquals(403, statusOf(url))

        waitForMeWithNotice()
        assertEquals(false, savedFlag())
    }

    @Test
    fun `the server turning a flag off leaves the screen at the next load`() {
        openGatedScreen()
        backend.features = mapOf(FLAG to false)

        InstrumentationRegistry.getInstrumentation().runOnMainSync { starter.start() }

        waitForMeWithNotice()
        assertEquals(false, savedFlag())
    }

    @Test
    fun `an existing installation id is sent unchanged with every request`() {
        markOnboardingSeen()
        val id = "0b7f3c1e-1111-4222-8333-444455556666"
        runBlocking { keyValueStores.create("heartbeat").putString("installation_id", id) }

        launch()
        waitForText("Bulbasaur")

        assertEquals(setOf<String?>(id), backend.installationIds.toSet())
        assertEquals(id, runBlocking { keyValueStores.create("heartbeat").observeString("installation_id").first() })
    }

    private companion object {
        const val FLAG = "credit_balance"
    }
}
