package com.khangtm.pokepoke.e2e

import androidx.compose.material3.Text
import androidx.navigation3.runtime.NavKey
import androidx.test.platform.app.InstrumentationRegistry
import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureFlagStarter
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.shadows.ShadowToast

/**
 * Feature flags in the whole app (docs/tasks.md T36). No screen of the app is behind a flag yet, so this test adds one
 * (`test/quiz`, flag `quiz`). The store names are spelled out: the debug tool writes them without depending on the feature.
 */
@HiltAndroidTest
class FeatureFlagE2eTest : E2eTest() {

    private data object GatedNavKey : NavKey, FeatureGated {
        override val feature = AppFeature.QUIZ
    }

    private data object MembersNavKey : NavKey, FeatureGated, RequiresAuth {
        override val feature = AppFeature.QUIZ
    }

    @Module
    @InstallIn(SingletonComponent::class)
    object GatedScreenModule {
        @Provides
        @IntoSet
        fun provideInstaller(): EntryProviderInstaller = EntryProviderInstaller { scope ->
            scope.entry<GatedNavKey> { Text(GATED_TEXT) }
            scope.entry<MembersNavKey> { Text(MEMBERS_TEXT) }
        }

        @Provides
        @IntoSet
        fun provideDeepLinkHandler(): DeepLinkHandler = DeepLinkHandler { link ->
            when (link.segments) {
                listOf("test", "quiz") -> NavRequest.ResetTo(listOf(HomeNavKey, GatedNavKey))
                listOf("test", "members") -> NavRequest.ResetTo(listOf(HomeNavKey, MembersNavKey))
                else -> null
            }
        }
    }

    @Inject lateinit var starter: FeatureFlagStarter
    @Inject lateinit var client: OkHttpClient

    private val gatedLink get() = deepLink("test/quiz")

    private fun saveFlag(store: String, enabled: Boolean) = runBlocking {
        keyValueStores.create(store).putBoolean("quiz", enabled)
    }

    private fun savedFlag(): Boolean? = runBlocking { keyValueStores.create("feature_flags").observeBoolean("quiz").first() }

    private fun openGatedScreen(enabledBy: String = "feature_flags") {
        markOnboardingSeen()
        saveFlag(enabledBy, true)
        launch(gatedLink)
        waitForText(GATED_TEXT)
    }

    private fun waitForHomeWithNotice() {
        waitForText("Bulbasaur")
        waitFor("the paused notice") { ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused) }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    @Test
    fun `a deeplink to a screen whose flag is off ends on Home with a notice`() {
        markOnboardingSeen()

        launch(gatedLink)

        waitForHomeWithNotice()
    }

    /** Flags are per user: nothing is saved yet, so the screen opens only if the app waits for the load after sign in. */
    @Test
    fun `right after sign in the screen waits for the flags of that user`() {
        markOnboardingSeen()
        backend.features = mapOf("quiz" to true)
        launch(deepLink("test/members"))

        signIn()

        waitForText(MEMBERS_TEXT)
        assertEquals(listOf(HomeNavKey, MembersNavKey), backStack())
        assertEquals(true, savedFlag())
    }

    @Test
    fun `a saved flag opens the screen offline from the server`() {
        openGatedScreen()

        assertEquals(listOf(HomeNavKey, GatedNavKey), backStack())
    }

    @Test
    fun `a flag forced on by the debug tool opens the screen, and turning it off leaves it`() {
        openGatedScreen(enabledBy = "feature_flag_overrides")

        saveFlag("feature_flag_overrides", false)

        waitForHomeWithNotice()
    }

    @Test
    fun `403 feature_disabled turns the flag off and leaves the screen`() {
        openGatedScreen()
        backend.disabledApi = "quiz"

        val url = BackendServerRule.baseUrl + "v1/quizzes/random"
        client.newCall(Request.Builder().url(url).build()).execute().use { assertEquals(403, it.code) }

        waitForHomeWithNotice()
        assertEquals(false, savedFlag())
    }

    @Test
    fun `the server turning a flag off leaves the screen at the next load`() {
        openGatedScreen()
        backend.features = mapOf("quiz" to false)

        InstrumentationRegistry.getInstrumentation().runOnMainSync { starter.start() }

        waitForHomeWithNotice()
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
        const val GATED_TEXT = "Gated test screen"
        const val MEMBERS_TEXT = "Gated members screen"
    }
}
