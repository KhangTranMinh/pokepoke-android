package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.AppVersion
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.analytics.api.ObserveTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.analytics.api.SetTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.appearance.api.Appearance
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey
import com.khangtm.pokepoke.feature.appearance.api.AppearanceSelection
import com.khangtm.pokepoke.feature.appearance.api.ObserveAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.RefreshAccountUseCase
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.inapp.api.GetPromotionsEnabledUseCase
import com.khangtm.pokepoke.feature.inapp.api.SetPromotionsEnabledUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.profile.api.SessionsNavKey
import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage
import com.khangtm.pokepoke.feature.profile.impl.domain.usecase.GetAppLanguageUseCase
import com.khangtm.pokepoke.feature.profile.impl.domain.usecase.GetAppVersionUseCase
import com.khangtm.pokepoke.feature.profile.impl.domain.usecase.SetAppLanguageUseCase
import com.khangtm.pokepoke.feature.payment.api.ObserveKnownPlanTierUseCase
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey
import com.khangtm.pokepoke.ui.common.UiText
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val session = FakeAuthSession()
    private var language: AppResult<AppLanguage> = AppResult.Success(AppLanguage.SYSTEM)
    private var setResult: AppResult<Unit> = AppResult.Success(Unit)
    private val setCalls = mutableListOf<AppLanguage>()
    private var version: AppResult<AppVersion> = AppResult.Success(AppVersion("1.0.0", 1))
    private val navigator = FakeNavigator(initialStack = listOf(ProfileNavKey))
    private var refreshResult: AppResult<Unit> = AppResult.Success(Unit)
    private var refreshCount = 0
    private val creditEnabled = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(false))
    private val topupEnabled = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(false))
    private val subscriptionEnabled = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(false))
    private val creditBalance = MutableStateFlow<AppResult<CreditBalance?>>(AppResult.Success(null))
    private var creditRefreshCount = 0
    private val knownPlan = MutableStateFlow<AppResult<PlanTier?>>(AppResult.Success(null))
    private val tracking = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true))
    private var setTrackingResult: AppResult<Unit> = AppResult.Success(Unit)
    private val setTrackingCalls = mutableListOf<Boolean>()
    private val user = Session("u1", "ash@example.com", "Ash Ketchum", 1_000L)

    private val appearance = MutableStateFlow<Appearance?>(null)
    private val appearanceEnabled = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(false))
    private var appearanceRefreshes = 0

    private val inAppEnabled = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(false))
    private var getPromotions: suspend () -> AppResult<Boolean> = { AppResult.Success(true) }
    private var setPromotions: suspend (Boolean) -> AppResult<Boolean> = { AppResult.Success(it) }
    private val promotionChanges = mutableListOf<Boolean>()

    private fun viewModel() = ProfileViewModel(
        observeAuthState = session.observeAuthState,
        logout = session.logout,
        refreshAccount = RefreshAccountUseCase {
            refreshCount++
            refreshResult
        },
        getAppLanguage = GetAppLanguageUseCase { language },
        setAppLanguage = SetAppLanguageUseCase {
            setCalls += it
            setResult
        },
        getAppVersion = GetAppVersionUseCase { version },
        observeAppearance = ObserveAppearanceUseCase { appearance.map { AppResult.Success(it) } },
        refreshAppearance = RefreshAppearanceUseCase {
            appearanceRefreshes++
            AppResult.Success(Unit)
        },
        observeFeatureEnabled = ObserveFeatureEnabledUseCase { feature ->
            when (feature) {
                AppFeature.CREDIT_BALANCE -> creditEnabled
                AppFeature.TOPUP -> topupEnabled
                AppFeature.SUBSCRIPTION -> subscriptionEnabled
                AppFeature.APPEARANCE -> appearanceEnabled
                AppFeature.INAPP -> inAppEnabled
                else -> error("$feature is not asked for")
            }
        },
        observeCreditBalance = ObserveCreditBalanceUseCase { creditBalance },
        observeKnownPlanTier = ObserveKnownPlanTierUseCase { knownPlan },
        refreshCredit = RefreshCreditUseCase {
            creditRefreshCount++
            AppResult.Success(Unit)
        },
        observeTrackingEnabled = ObserveTrackingEnabledUseCase { tracking },
        setTrackingEnabled = SetTrackingEnabledUseCase {
            setTrackingCalls += it
            setTrackingResult
        },
        getPromotionsEnabled = GetPromotionsEnabledUseCase { getPromotions() },
        setPromotionsEnabled = SetPromotionsEnabledUseCase {
            promotionChanges += it
            setPromotions(it)
        },
        navigator = navigator,
    )

    private fun TestScope.signedInWithPromotions(): ProfileViewModel {
        inAppEnabled.value = AppResult.Success(true)
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()
        return vm
    }

    @Test
    fun `no switch for promotional messages signed out or with the flag off`() = runTest {
        inAppEnabled.value = AppResult.Success(true)
        val vm = viewModel()
        advanceUntilIdle()
        assertNull(vm.uiState.value.promotions)

        inAppEnabled.value = AppResult.Success(false)
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        advanceUntilIdle()
        assertNull(vm.uiState.value.promotions)
    }

    @Test
    fun `an unknown value cannot be changed, and is asked again when the tab is shown`() = runTest {
        getPromotions = { AppResult.Failure(AppError.NoConnection) }
        val vm = signedInWithPromotions()
        assertEquals(PromotionsRow(enabled = null), vm.uiState.value.promotions)
        vm.onAction(ProfileUiAction.SetPromotions(true))
        advanceUntilIdle()
        assertEquals(emptyList<Boolean>(), promotionChanges)

        getPromotions = { AppResult.Success(false) }
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()
        assertEquals(PromotionsRow(enabled = false), vm.uiState.value.promotions)
    }

    @Test
    fun `the switch changes at once and stays when saved`() = runTest {
        val answer = CompletableDeferred<AppResult<Boolean>>()
        setPromotions = { answer.await() }
        val vm = signedInWithPromotions()

        vm.onAction(ProfileUiAction.SetPromotions(false))
        assertEquals(PromotionsRow(enabled = false, isSaving = true), vm.uiState.value.promotions)
        vm.onAction(ProfileUiAction.SetPromotions(true))
        answer.complete(AppResult.Success(false))
        advanceUntilIdle()

        assertEquals(PromotionsRow(enabled = false), vm.uiState.value.promotions)
        assertEquals(listOf(false), promotionChanges)
    }

    @Test
    fun `a failed save puts the switch back with a message`() = runTest {
        setPromotions = { AppResult.Failure(AppError.NoConnection) }
        val vm = signedInWithPromotions()

        vm.onAction(ProfileUiAction.SetPromotions(false))
        advanceUntilIdle()

        assertEquals(PromotionsRow(enabled = true), vm.uiState.value.promotions)
        assertEquals(UiText.Res(R.string.profile_promotions_error), vm.uiState.value.message?.text)
    }

    @Test
    fun `an answer asked before a change does not undo it`() = runTest {
        val vm = signedInWithPromotions()
        val late = CompletableDeferred<AppResult<Boolean>>()
        getPromotions = { late.await() }
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        vm.onAction(ProfileUiAction.SetPromotions(false))
        advanceUntilIdle()
        late.complete(AppResult.Success(true))
        advanceUntilIdle()

        assertEquals(PromotionsRow(enabled = false), vm.uiState.value.promotions)
    }

    @Test
    fun `late answers for the user before are dropped`() = runTest {
        val late = CompletableDeferred<AppResult<Boolean>>()
        setPromotions = { late.await() }
        val vm = signedInWithPromotions()
        vm.onAction(ProfileUiAction.SetPromotions(false))
        advanceUntilIdle()

        getPromotions = { AppResult.Success(true) }
        session.state.value = AppResult.Success(AuthState.LoggedIn(user.copy(userId = "u2")))
        advanceUntilIdle()
        late.complete(AppResult.Failure(AppError.NoConnection))
        advanceUntilIdle()

        assertEquals(PromotionsRow(enabled = true), vm.uiState.value.promotions)
        assertNull(vm.uiState.value.message)
    }

    @Test
    fun `the share usage switch follows the saved choice, signed out too`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.shareUsage)

        tracking.value = AppResult.Success(false)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.shareUsage)
    }

    @Test
    fun `an unreadable choice shows the switch off`() = runTest {
        tracking.value = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.shareUsage)
    }

    @Test
    fun `toggling the switch saves the choice and reports a failure`() = runTest {
        val vm = viewModel()
        vm.onAction(ProfileUiAction.SetShareUsage(false))
        advanceUntilIdle()
        assertEquals(listOf(false), setTrackingCalls)
        assertNull(vm.uiState.value.message)

        setTrackingResult = AppResult.Failure(AppError.Unknown())
        vm.onAction(ProfileUiAction.SetShareUsage(true))
        advanceUntilIdle()
        assertEquals(UiText.Res(R.string.profile_share_usage_error), vm.uiState.value.message?.text)
    }

    @Test
    fun `auth is null until the first emission`() = runTest {
        val vm = viewModel()

        assertNull(vm.uiState.value.auth)
        advanceUntilIdle()
        assertEquals(AuthState.LoggedOut, vm.uiState.value.auth)
    }

    @Test
    fun `LoggedIn is shown`() = runTest {
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(AuthState.LoggedIn(user), vm.uiState.value.auth)
    }

    @Test
    fun `an auth failure is treated as LoggedOut`() = runTest {
        session.state.value = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(AuthState.LoggedOut, vm.uiState.value.auth)
    }

    @Test
    fun `login and logout emissions update the state`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        advanceUntilIdle()
        assertEquals(AuthState.LoggedIn(user), vm.uiState.value.auth)

        session.state.value = AppResult.Success(AuthState.LoggedOut)
        advanceUntilIdle()
        assertEquals(AuthState.LoggedOut, vm.uiState.value.auth)
    }

    @Test
    fun `language and version are read at start`() = runTest {
        language = AppResult.Success(AppLanguage.VIETNAMESE)
        version = AppResult.Success(AppVersion("2.1.0", 7))
        val vm = viewModel()

        assertEquals(AppLanguage.VIETNAMESE, vm.uiState.value.language)
        assertEquals("2.1.0 (7)", vm.uiState.value.appVersion)
    }

    @Test
    fun `language and version failures fall back to defaults`() = runTest {
        language = AppResult.Failure(AppError.Unknown())
        version = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()

        assertEquals(AppLanguage.SYSTEM, vm.uiState.value.language)
        assertEquals("", vm.uiState.value.appVersion)
    }

    @Test
    fun `signed in refreshes the account once, even when the stored session changes`() = runTest {
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(1, refreshCount)

        // The refresh itself rewrites the stored name: the auth state emits again, no second request.
        val renamed = user.copy(displayName = "Ash K.")
        session.state.value = AppResult.Success(AuthState.LoggedIn(renamed))
        advanceUntilIdle()

        assertEquals(1, refreshCount)
        assertEquals(AuthState.LoggedIn(renamed), vm.uiState.value.auth)
    }

    @Test
    fun `a failed account refresh is ignored and the stored data stays`() = runTest {
        refreshResult = AppResult.Failure(AppError.NoConnection)
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(1, refreshCount)
        assertEquals(AuthState.LoggedIn(user), vm.uiState.value.auth)
        assertNull(vm.uiState.value.message)
    }

    @Test
    fun `signed out does not refresh, signing in later does`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(0, refreshCount)

        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        advanceUntilIdle()

        assertEquals(1, refreshCount)
        assertEquals(AuthState.LoggedIn(user), vm.uiState.value.auth)
    }

    @Test
    fun `OpenSessions pushes the sessions screen`() = runTest {
        val vm = viewModel()

        vm.onAction(ProfileUiAction.OpenSessions)

        assertEquals(listOf<NavRequest>(NavRequest.Push(SessionsNavKey)), navigator.requests)
    }

    @Test
    fun `Login pushes the login screen with no pending request`() = runTest {
        val vm = viewModel()

        vm.onAction(ProfileUiAction.Login)

        assertEquals(listOf<NavRequest>(NavRequest.Push(LoginNavKey(pending = null))), navigator.requests)
    }

    @Test
    fun `the language picker opens and dismisses`() = runTest {
        val vm = viewModel()

        vm.onAction(ProfileUiAction.OpenLanguagePicker)
        assertTrue(vm.uiState.value.showLanguagePicker)

        vm.onAction(ProfileUiAction.DismissLanguagePicker)
        assertFalse(vm.uiState.value.showLanguagePicker)
    }

    @Test
    fun `SelectLanguage success updates the language and closes the picker`() = runTest {
        val vm = viewModel()
        vm.onAction(ProfileUiAction.OpenLanguagePicker)

        vm.onAction(ProfileUiAction.SelectLanguage(AppLanguage.ENGLISH))

        assertEquals(listOf(AppLanguage.ENGLISH), setCalls)
        assertEquals(AppLanguage.ENGLISH, vm.uiState.value.language)
        assertFalse(vm.uiState.value.showLanguagePicker)
        assertNull(vm.uiState.value.message)
    }

    @Test
    fun `SelectLanguage failure keeps the language and shows a message`() = runTest {
        setResult = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()
        vm.onAction(ProfileUiAction.OpenLanguagePicker)

        vm.onAction(ProfileUiAction.SelectLanguage(AppLanguage.ENGLISH))

        assertEquals(AppLanguage.SYSTEM, vm.uiState.value.language)
        assertFalse(vm.uiState.value.showLanguagePicker)
        assertEquals(UiText.Res(R.string.profile_language_error, emptyList()), vm.uiState.value.message?.text)
    }

    @Test
    fun `Logout asks for confirmation and DismissLogout cancels without logging out`() = runTest {
        val vm = viewModel()

        vm.onAction(ProfileUiAction.Logout)
        assertTrue(vm.uiState.value.showLogoutConfirm)

        vm.onAction(ProfileUiAction.DismissLogout)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.showLogoutConfirm)
        assertEquals(0, session.logoutCount)
        assertTrue(navigator.requests.isEmpty())
    }

    @Test
    fun `ConfirmLogout closes the dialog, logs out and resets to the profile tab`() = runTest {
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(ProfileUiAction.Logout)

        vm.onAction(ProfileUiAction.ConfirmLogout)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.showLogoutConfirm)
        assertEquals(1, session.logoutCount)
        assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(ProfileNavKey))), navigator.requests)
        assertEquals(AuthState.LoggedOut, vm.uiState.value.auth)
        assertNull(vm.uiState.value.message)
    }

    @Test
    fun `ConfirmLogout failure still resets and shows a message`() = runTest {
        session.logoutResult = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()
        advanceUntilIdle()

        vm.onAction(ProfileUiAction.ConfirmLogout)
        advanceUntilIdle()

        assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(ProfileNavKey))), navigator.requests)
        assertEquals(UiText.Res(R.string.profile_logout_error, emptyList()), vm.uiState.value.message?.text)
    }

    @Test
    fun `MessageShown clears the message`() = runTest {
        setResult = AppResult.Failure(AppError.Unknown())
        val vm = viewModel()
        vm.onAction(ProfileUiAction.SelectLanguage(AppLanguage.ENGLISH))

        vm.onAction(ProfileUiAction.MessageShown)

        assertNull(vm.uiState.value.message)
    }

    private fun signedIn() {
        session.state.value = AppResult.Success(AuthState.LoggedIn(user))
    }

    @Test
    fun `the subscription row needs a signed-in user and its flag, names a known plan and opens the plans`() = runTest {
        subscriptionEnabled.value = AppResult.Success(true)
        val vm = viewModel()
        advanceUntilIdle()
        assertNull(vm.uiState.value.subscription)

        signedIn()
        advanceUntilIdle()
        assertEquals(SubscriptionRow(plan = null), vm.uiState.value.subscription)
        knownPlan.value = AppResult.Success(PlanTier.YEARLY)
        advanceUntilIdle()
        assertEquals(SubscriptionRow(PlanTier.YEARLY), vm.uiState.value.subscription)
        vm.onAction(ProfileUiAction.OpenSubscription)
        assertEquals(listOf<NavRequest>(NavRequest.Push(SubscriptionNavKey)), navigator.requests)

        subscriptionEnabled.value = AppResult.Success(false)
        advanceUntilIdle()
        assertNull(vm.uiState.value.subscription)
    }

    @Test
    fun `the payment history is there with either flag and opens the history`() = runTest {
        signedIn()
        val vm = viewModel()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.showsPaymentHistory)

        for ((topUp, plans) in listOf(true to false, false to true, true to true)) {
            topupEnabled.value = AppResult.Success(topUp)
            subscriptionEnabled.value = AppResult.Success(plans)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.showsPaymentHistory)
        }
        vm.onAction(ProfileUiAction.OpenPaymentHistory)

        assertEquals(listOf<NavRequest>(NavRequest.Push(TransactionsNavKey)), navigator.requests)
    }

    @Test
    fun `with only topup on the credit row has no number and no balance is loaded`() = runTest {
        signedIn()
        topupEnabled.value = AppResult.Success(true)
        creditBalance.value = AppResult.Success(CreditBalance(70, isStale = false))
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        assertEquals(CreditRow(null), vm.uiState.value.credit)
        assertEquals(0, creditRefreshCount)

        creditEnabled.value = AppResult.Success(true)
        advanceUntilIdle()
        assertEquals(CreditRow(CreditBalance(70, isStale = false)), vm.uiState.value.credit)
    }

    @Test
    fun `no credit row while the flag is off, and nothing is loaded`() = runTest {
        signedIn()
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        assertNull(vm.uiState.value.credit)
        assertEquals(0, creditRefreshCount)
    }

    @Test
    fun `no credit row when signed out, and nothing is loaded`() = runTest {
        creditEnabled.value = AppResult.Success(true)
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        assertNull(vm.uiState.value.credit)
        assertEquals(0, creditRefreshCount)
    }

    @Test
    fun `the row follows the saved balance and goes away with the flag`() = runTest {
        signedIn()
        creditEnabled.value = AppResult.Success(true)
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(CreditRow(null), vm.uiState.value.credit)

        creditBalance.value = AppResult.Success(CreditBalance(70, isStale = true))
        advanceUntilIdle()
        assertEquals(CreditRow(CreditBalance(70, isStale = true)), vm.uiState.value.credit)

        creditEnabled.value = AppResult.Success(false)
        advanceUntilIdle()
        assertNull(vm.uiState.value.credit)
    }

    @Test
    fun `the balance is loaded every time the tab is shown, and after sign in`() = runTest {
        creditEnabled.value = AppResult.Success(true)
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        signedIn()
        advanceUntilIdle()
        assertEquals(1, creditRefreshCount)

        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()
        assertEquals(2, creditRefreshCount)
    }

    @Test
    fun `OpenCredit pushes the Credit page`() = runTest {
        val vm = viewModel()

        vm.onAction(ProfileUiAction.OpenCredit)

        assertEquals(NavRequest.Push(CreditNavKey), navigator.requests.last())
    }

    @Test
    fun `with the flag off the saved copy is neither drawn nor refreshed`() = runTest {
        signedIn()
        appearance.value = savedAppearance(effectiveFrame = "basic")
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        assertNull(vm.uiState.value.appearance)
        assertEquals(0, appearanceRefreshes)
    }

    @Test
    fun `the header draws what is effective, not what was picked, and refreshes when shown`() = runTest {
        signedIn()
        appearanceEnabled.value = AppResult.Success(true)
        appearance.value = savedAppearance(effectiveFrame = null)
        val vm = viewModel()
        vm.onAction(ProfileUiAction.Shown)
        advanceUntilIdle()

        assertEquals(AppearanceRow("https://img/25.png", frameId = null), vm.uiState.value.appearance)
        assertEquals(1, appearanceRefreshes)

        vm.onAction(ProfileUiAction.OpenAppearance)
        assertEquals(NavRequest.Push(AppearanceNavKey), navigator.requests.last())
    }

    private fun savedAppearance(effectiveFrame: String?) = Appearance(
        selected = AppearanceSelection(25, "gold", null, null),
        effective = AppearanceSelection(25, effectiveFrame, null, null),
        avatarImageUrl = "https://img/25.png",
    )
}
