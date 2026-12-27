package com.khangtm.pokepoke.feature.inapp.impl.presentation

import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.model.InAppAction
import com.khangtm.pokepoke.feature.inapp.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inapp.impl.domain.model.PreparedInAppMessage
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.LoadInAppMessagesUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.ObserveInAppPendingUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.OpenInAppLinkUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.PrepareInAppMessageUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.RecordInAppActionUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.SyncInAppActionsUseCase
import com.khangtm.pokepoke.feature.inapp.impl.message
import com.khangtm.pokepoke.feature.inapp.impl.signedIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InAppViewModelTest {

    private data object Screen : NavKey
    private data object Busy : NavKey, NoInterruption

    private val auth = FakeAuthSession().apply { state.value = signedIn("u1") }
    private val flag = MutableStateFlow(true)
    private val announced = MutableStateFlow(0L)
    private val navigator = FakeNavigator(listOf(Screen))
    private var server = listOf(message("a"), message("b"))
    private var loads = 0
    private var syncs = 0
    private val expired = mutableSetOf<String>()
    private val records = mutableListOf<Triple<String, String, InAppAction>>()
    private val links = mutableListOf<String>()

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        block()
    }

    private fun viewModel() = InAppViewModel(
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = ObserveFeatureEnabledUseCase { flag.map { AppResult.Success(it) } },
        observePending = ObserveInAppPendingUseCase { announced.map { AppResult.Success(it) } },
        syncActions = SyncInAppActionsUseCase { AppResult.Success(Unit).also { syncs++ } },
        loadMessages = LoadInAppMessagesUseCase { AppResult.Success(server).also { loads++ } },
        prepareMessage = PrepareInAppMessageUseCase { message: InAppMessage ->
            AppResult.Success(PreparedInAppMessage(message, false).takeUnless { message.id in expired })
        },
        recordAction = RecordInAppActionUseCase { user, id, action ->
            AppResult.Success(Unit).also { records += Triple(user, id, action) }
        },
        openLink = OpenInAppLinkUseCase { AppResult.Success(Unit).also { _ -> links += it } },
        navigator = navigator,
    )

    private fun InAppViewModel.open() {
        onAction(InAppUiAction.WindowFocus(true))
        onAction(InAppUiAction.Foreground)
    }

    private val InAppViewModel.shown get() = uiState.value.message?.message?.id

    private fun TestScope.go(key: NavKey) {
        navigator.execute(NavRequest.ResetTo(listOf(key)))
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    @Test
    fun `one message per app open, the next one after the background`() = test {
        val viewModel = viewModel()
        viewModel.open()
        assertEquals("a", viewModel.shown)

        viewModel.onAction(InAppUiAction.Dismissed)
        announced.value = 1
        advanceTimeBy(60_000)
        assertNull(viewModel.shown)

        server = listOf(message("b"))
        viewModel.onAction(InAppUiAction.Background)
        viewModel.onAction(InAppUiAction.Foreground)

        assertEquals("b", viewModel.shown)
        assertEquals(
            listOf(
                Triple("u1", "a", InAppAction.SHOWN),
                Triple("u1", "a", InAppAction.DISMISSED),
                Triple("u1", "b", InAppAction.SHOWN),
            ),
            records,
        )
    }

    @Test
    fun `a rotation neither shows it again nor loses it`() = test {
        val viewModel = viewModel()
        viewModel.open()

        // The new window reports its focus and its start again; no Background in between.
        viewModel.onAction(InAppUiAction.WindowFocus(false))
        viewModel.onAction(InAppUiAction.Foreground)
        viewModel.onAction(InAppUiAction.WindowFocus(true))

        assertEquals("a", viewModel.shown)
        assertEquals(1, records.size)
        assertEquals(1, loads)
    }

    @Test
    fun `waits for a screen that may be interrupted, and for nothing to be over it`() = test {
        go(Busy)
        val viewModel = viewModel()
        viewModel.open()
        assertNull(viewModel.shown)

        viewModel.onAction(InAppUiAction.WindowFocus(false))
        go(Screen)
        assertNull(viewModel.shown)
        assertEquals(emptyList<Any>(), records)

        viewModel.onAction(InAppUiAction.WindowFocus(true))

        assertEquals("a", viewModel.shown)
    }

    @Test
    fun `is removed when the screen becomes one that may not be interrupted`() = test {
        val viewModel = viewModel()
        viewModel.open()

        go(Busy)
        assertNull(viewModel.shown)
        go(Screen)

        assertNull(viewModel.shown)
        assertEquals(listOf(Triple("u1", "a", InAppAction.SHOWN)), records)
    }

    @Test
    fun `an expired one is skipped for the next`() = test {
        expired += "a"
        val viewModel = viewModel()
        viewModel.open()

        assertEquals("b", viewModel.shown)
    }

    @Test
    fun `announcements load at most once in ten seconds`() = test {
        server = emptyList()
        val viewModel = viewModel()
        viewModel.open()
        assertEquals(1, loads)

        repeat(5) { announced.value += 1 }
        advanceTimeBy(9_999)
        runCurrent()
        assertEquals(1, loads)
        advanceTimeBy(2)
        assertEquals(2, loads)

        // Quiet: no loop of its own. Much later an announcement loads at once.
        advanceTimeBy(60_000)
        assertEquals(2, loads)
        announced.value += 1
        assertEquals(3, loads)
    }

    @Test
    fun `an announced message is shown when it arrives`() = test {
        server = emptyList()
        val viewModel = viewModel()
        viewModel.open()
        advanceTimeBy(11_000)

        server = listOf(message("new"))
        announced.value = 1

        assertEquals("new", viewModel.shown)
    }

    @Test
    fun `nothing is loaded signed out or with the flag off, what waits to be sent still goes`() = test {
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        flag.value = false
        val viewModel = viewModel()
        viewModel.open()
        assertEquals(0, loads + syncs)

        auth.state.value = signedIn("u1")
        assertEquals(0, loads)
        assertEquals(1, syncs)

        flag.value = true
        assertEquals("a", viewModel.shown)

        flag.value = false
        assertNull(viewModel.shown)
    }

    @Test
    fun `a sign-out removes it, and the next user gets their own`() = test {
        val viewModel = viewModel()
        viewModel.open()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        assertNull(viewModel.shown)
        viewModel.onAction(InAppUiAction.Dismissed)

        server = listOf(message("theirs"))
        viewModel.onAction(InAppUiAction.Background)
        viewModel.onAction(InAppUiAction.Foreground)
        auth.state.value = signedIn("u2")

        assertEquals("theirs", viewModel.shown)
        assertEquals(
            listOf(Triple("u1", "a", InAppAction.SHOWN), Triple("u2", "theirs", InAppAction.SHOWN)),
            records,
        )
    }

    @Test
    fun `the button closes, records and opens the link, once`() = test {
        val viewModel = viewModel()
        viewModel.open()

        viewModel.onAction(InAppUiAction.Clicked)
        viewModel.onAction(InAppUiAction.Clicked)

        assertNull(viewModel.shown)
        assertEquals(listOf("quiz"), links)
        assertEquals(InAppAction.CLICKED, records.last().third)
        assertEquals(2, records.size)
    }

    @Test
    fun `without a link the button only closes`() = test {
        server = listOf(message("a", link = null))
        val viewModel = viewModel()
        viewModel.open()

        viewModel.onAction(InAppUiAction.Clicked)

        assertNull(viewModel.shown)
        assertEquals(emptyList<String>(), links)
    }
}
