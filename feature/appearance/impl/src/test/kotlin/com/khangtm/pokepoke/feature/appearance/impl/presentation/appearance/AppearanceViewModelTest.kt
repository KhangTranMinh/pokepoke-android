package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.appearance.api.Appearance
import com.khangtm.pokepoke.feature.appearance.api.AppearanceSelection
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.FrameOption
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.SaveOutcome
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.ThemeOption
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ObserveAppearanceDetailsUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.SaveAppearanceUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.payment.api.GetPlanTierUseCase
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTypeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val session = FakeAuthSession()
    private val navigator = FakeNavigator()
    private val saved = MutableStateFlow<AppearanceDetails?>(null)
    private var refreshResult: AppResult<Unit> = AppResult.Success(Unit)
    private var planTier: AppResult<PlanTier?> = AppResult.Success(PlanTier.NONE)
    private var saveResult: AppResult<SaveOutcome> = AppResult.Success(SaveOutcome.Saved)
    private val subscriptionFlag = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true))
    private val changes = mutableListOf<AppearanceChange>()

    @Before
    fun setMain() {
        Dispatchers.setMain(dispatcher)
        session.state.value = AppResult.Success(AuthState.LoggedIn(Session("u1", "a@b.c", "Ash", 0L)))
    }

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun test(body: suspend TestScope.() -> Unit) = runTest(dispatcher) { body() }

    private fun TestScope.shownViewModel() = AppearanceViewModel(
        observeDetails = ObserveAppearanceDetailsUseCase { saved.map { AppResult.Success(it) } },
        refreshAppearance = RefreshAppearanceUseCase { refreshResult },
        saveAppearance = SaveAppearanceUseCase {
            changes += it
            saveResult
        },
        getPlanTier = GetPlanTierUseCase { planTier },
        observeAuthState = session.observeAuthState,
        observeFeatureEnabled = ObserveFeatureEnabledUseCase { subscriptionFlag },
        navigator = navigator,
    ).also {
        it.onAction(AppearanceUiAction.Shown)
        advanceUntilIdle()
    }

    private fun details(selectedFrame: String?, effectiveFrame: String?, avatar: Int? = 25) = AppearanceDetails(
        Appearance(
            selected = AppearanceSelection(avatar, selectedFrame, null, null),
            effective = AppearanceSelection(avatar, effectiveFrame, null, null),
            avatarImageUrl = null,
        ),
        listOf(
            FrameOption("basic", PlanTier.MONTHLY),
            FrameOption("gold", PlanTier.YEARLY),
            FrameOption("diamond", null),
        ),
        listOf(
            ThemeOption("fire", PlanTier.MONTHLY),
            ThemeOption("dragon", PlanTier.YEARLY),
            ThemeOption("shadow", null),
        ),
    )

    private val AppearanceViewModel.ready get() = uiState.value.content as AppearanceContent.Ready

    private fun AppearanceViewModel.choice(id: String?) = ready.frames.single { it.id == id }

    private fun AppearanceViewModel.act(scope: TestScope, action: AppearanceUiAction) {
        onAction(action)
        scope.advanceUntilIdle()
    }

    @Test
    fun `the themes it offers are the ones the design system can draw`() {
        assertEquals(PokeTypeTheme.entries.map { it.id }.toSet(), AppearanceViewModel.DRAWN_THEMES)
    }

    @Test
    fun `the effective frame is drawn and the picked one waits for the plan`() = test {
        saved.value = details(selectedFrame = "gold", effectiveFrame = null)

        val vm = shownViewModel()

        assertNull(vm.ready.frameId)
        assertTrue(vm.choice(null).isCurrent)
        assertTrue(vm.choice("gold").isWaiting)
        assertTrue(vm.choice("gold").isLocked)
        assertTrue(vm.choice("basic").isLocked)
        assertEquals("Ash", vm.uiState.value.name)
    }

    @Test
    fun `a monthly plan unlocks the basic frame only, an unknown plan locks nothing`() = test {
        saved.value = details(selectedFrame = null, effectiveFrame = null)
        planTier = AppResult.Success(PlanTier.MONTHLY)
        val vm = shownViewModel()
        assertEquals(listOf(false, false, true), vm.ready.frames.map { it.isLocked })

        planTier = AppResult.Failure(AppError.NoConnection)
        vm.act(this, AppearanceUiAction.Shown)

        assertEquals(listOf(false, false, false), vm.ready.frames.map { it.isLocked })
    }

    @Test
    fun `a frame this version does not know is not listed and is shown as none`() = test {
        saved.value = details(selectedFrame = "diamond", effectiveFrame = "diamond")

        val vm = shownViewModel()

        assertEquals(listOf(null, "basic", "gold"), vm.ready.frames.map { it.id })
        assertTrue(vm.choice(null).isCurrent)
    }

    @Test
    fun `a locked frame opens the plans, not while subscriptions are off`() = test {
        saved.value = details(selectedFrame = null, effectiveFrame = null)
        val vm = shownViewModel()

        vm.act(this, AppearanceUiAction.PickFrame("gold"))
        assertEquals(listOf<NavRequest>(NavRequest.Push(SubscriptionNavKey)), navigator.requests)
        assertTrue(changes.isEmpty())

        subscriptionFlag.value = AppResult.Success(false)
        advanceUntilIdle()
        vm.act(this, AppearanceUiAction.PickFrame("gold"))
        assertEquals(1, navigator.requests.size)
    }

    @Test
    fun `plan_required shows which plan and updates the locks`() = test {
        saved.value = details(selectedFrame = null, effectiveFrame = null)
        planTier = AppResult.Success(PlanTier.YEARLY)
        val vm = shownViewModel()
        saveResult = AppResult.Success(SaveOutcome.PlanRequired(PlanTier.YEARLY))
        planTier = AppResult.Success(PlanTier.NONE)

        vm.act(this, AppearanceUiAction.PickFrame("gold"))

        assertEquals(PlanRequired(PlanTier.YEARLY, canSubscribe = true), vm.uiState.value.planRequired)
        assertTrue(vm.choice("gold").isLocked)

        vm.act(this, AppearanceUiAction.SeePlans)
        assertNull(vm.uiState.value.planRequired)
        assertEquals(NavRequest.Push(SubscriptionNavKey), navigator.requests.last())
    }

    @Test
    fun `picking what is already drawn saves nothing`() = test {
        saved.value = details(selectedFrame = null, effectiveFrame = null)
        val vm = shownViewModel()

        vm.act(this, AppearanceUiAction.PickAvatar(25))
        vm.act(this, AppearanceUiAction.PickFrame(null))
        assertTrue(changes.isEmpty())

        vm.act(this, AppearanceUiAction.ChooseAvatar)
        assertTrue(vm.uiState.value.isPicking)
        vm.act(this, AppearanceUiAction.PickAvatar(null))
        assertEquals(listOf<AppearanceChange>(AppearanceChange.Avatar(null)), changes)
        assertEquals(false, vm.uiState.value.isPicking)
    }

    @Test
    fun `offline the saved copy stays with a message, without one there is an error to retry`() = test {
        refreshResult = AppResult.Failure(AppError.NoConnection)
        val vm = shownViewModel()
        assertEquals(AppearanceContent.Error(AppError.NoConnection), vm.uiState.value.content)

        saved.value = details(selectedFrame = null, effectiveFrame = null)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.content is AppearanceContent.Ready)
        assertTrue(vm.uiState.value.message != null)
    }

    @Test
    fun `themes are listed, locked by plan and saved like frames, unknown ones left out`() = test {
        saved.value = details(selectedFrame = null, effectiveFrame = null)
        planTier = AppResult.Success(PlanTier.MONTHLY)
        val vm = shownViewModel()

        assertEquals(listOf(null, "fire", "dragon"), vm.ready.themes.map { it.id })
        assertEquals(listOf(false, false, true), vm.ready.themes.map { it.isLocked })

        vm.act(this, AppearanceUiAction.PickTheme("dragon"))
        assertEquals(listOf<NavRequest>(NavRequest.Push(SubscriptionNavKey)), navigator.requests)
        vm.act(this, AppearanceUiAction.PickTheme("fire"))
        assertEquals(listOf<AppearanceChange>(AppearanceChange.Theme("fire")), changes)
    }
}
