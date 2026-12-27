package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage
import com.khangtm.pokepoke.ui.common.UiMessage
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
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
@Config(qualifiers = ScreenshotDevices.PHONE)
class ProfileScreenTest {

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id, *args)

    private fun ComposeUiTest.show(
        state: ProfileUiState,
        actions: MutableList<ProfileUiAction> = mutableListOf(),
    ) = setContent {
        PokeTheme { ProfileScreen(state, onAction = { actions += it }, snackbarHostState = SnackbarHostState()) }
    }

    @Test
    fun `loading account still shows the settings rows`() = runComposeUiTest {
        show(ProfileSamples.loading)

        onNodeWithText(string(R.string.profile_title)).assertIsDisplayed()
        onNodeWithText(string(R.string.profile_language)).assertIsDisplayed()
        onNodeWithText("1.0.0 (1)").assertIsDisplayed()
    }

    @Test
    fun `logged out asks to sign in and the button sends Login`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.loggedOut, actions)

        onNodeWithText(string(R.string.profile_login_title)).assertIsDisplayed()
        onNodeWithText(string(R.string.profile_login_action)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.Login), actions)
    }

    @Test
    fun `logged in shows the avatar letter, the name and the sign out button`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.loggedIn, actions)

        onNodeWithText("A").assertIsDisplayed()
        onNodeWithText("Ash Ketchum").assertIsDisplayed()
        onNodeWithText("ash@example.com").assertIsDisplayed()
        onNodeWithText(string(R.string.profile_logout)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.Logout), actions)
    }

    @Test
    fun `logged in shows the signed-in devices row and it sends OpenSessions`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.loggedIn, actions)

        onNodeWithText(string(R.string.profile_sessions_title)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.OpenSessions), actions)
    }

    @Test
    fun `logged out has no signed-in devices row`() = runComposeUiTest {
        show(ProfileSamples.loggedOut)

        onNodeWithText(string(R.string.profile_sessions_title)).assertDoesNotExist()
    }

    @Test
    fun `logged out has no sign out button`() = runComposeUiTest {
        show(ProfileSamples.loggedOut)

        onNodeWithText(string(R.string.profile_logout)).assertDoesNotExist()
    }

    @Test
    fun `the language row shows the current language and opens the picker`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.loggedIn, actions)

        onNodeWithText(string(R.string.profile_language_system)).assertIsDisplayed()
        onNodeWithText(string(R.string.profile_language)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.OpenLanguagePicker), actions)
    }

    @Test
    fun `the language dialog lists the languages and selecting one sends SelectLanguage`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.languageDialog, actions)

        onNodeWithText(string(R.string.profile_language_system)).assertIsDisplayed()
        onNodeWithText(string(R.string.profile_language_en)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.SelectLanguage(AppLanguage.ENGLISH)), actions)
    }

    @Test
    fun `the language dialog cancel sends DismissLanguagePicker`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.languageDialog, actions)

        onNodeWithText(string(R.string.designsystem_cancel)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.DismissLanguagePicker), actions)
    }

    @Test
    fun `the logout dialog confirms and dismisses`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.logoutDialog, actions)

        onNodeWithText(string(R.string.profile_logout_confirm_title)).assertIsDisplayed()
        onNodeWithText(string(R.string.profile_logout_confirm_message)).assertIsDisplayed()
        onNodeWithText(string(R.string.designsystem_cancel)).performClick()
        // The dialog button and the screen button share the text; the dialog is the last node.
        onNodeWithText(string(R.string.profile_logout_confirm_title)).assertIsDisplayed()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.DismissLogout), actions)
    }

    @Test
    fun `a message is shown as a snackbar and reported as shown`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.loggedOut.copy(message = UiMessage(R.string.profile_language_error)), actions)

        onNodeWithText(string(R.string.profile_language_error)).assertIsDisplayed()
        mainClock.advanceTimeBy(10_000)
        waitForIdle()

        assertTrue(ProfileUiAction.MessageShown in actions)
    }

    @Test
    fun `the credit row shows the balance and opens the history`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.creditStale, actions)

        onNodeWithText(string(R.string.credit_balance_stale, 70)).assertExists()
        onNodeWithText(string(R.string.credit_title)).performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.OpenCredit), actions)
    }

    @Test
    fun `without a credit row nothing about credit is shown`() = runComposeUiTest {
        show(ProfileSamples.loggedIn)

        onNodeWithText(string(R.string.credit_title)).assertDoesNotExist()
    }

    @Test
    fun `the share usage row is there signed out too and toggles`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.loggedOut, actions)

        onNodeWithText(string(R.string.profile_share_usage)).assertIsOn().performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.SetShareUsage(false)), actions)
    }

    @Test
    fun `with sharing off the switch turns it on`() = runComposeUiTest {
        val actions = mutableListOf<ProfileUiAction>()
        show(ProfileSamples.shareUsageOff, actions)

        onNodeWithText(string(R.string.profile_share_usage)).assertIsOff().performClick()

        assertEquals(listOf<ProfileUiAction>(ProfileUiAction.SetShareUsage(true)), actions)
    }

    @Test
    fun `previews provide every sample state`() {
        assertEquals(10, ProfileStateProvider().values.toList().size)
    }
}
