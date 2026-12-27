package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.api.ObserveTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.analytics.api.SetTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey
import com.khangtm.pokepoke.feature.appearance.api.ObserveAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.LogoutUseCase
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.auth.api.RefreshAccountUseCase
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
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey
import com.khangtm.pokepoke.ui.common.UiMessage
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ProfileViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    private val logout: LogoutUseCase,
    private val refreshAccount: RefreshAccountUseCase,
    getAppLanguage: GetAppLanguageUseCase,
    private val setAppLanguage: SetAppLanguageUseCase,
    getAppVersion: GetAppVersionUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observeCreditBalance: ObserveCreditBalanceUseCase,
    observeKnownPlanTier: ObserveKnownPlanTierUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    observeAppearance: ObserveAppearanceUseCase,
    private val refreshAppearance: RefreshAppearanceUseCase,
    observeTrackingEnabled: ObserveTrackingEnabledUseCase,
    private val setTrackingEnabled: SetTrackingEnabledUseCase,
    private val getPromotionsEnabled: GetPromotionsEnabledUseCase,
    private val setPromotionsEnabled: SetPromotionsEnabledUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            language = when (val result = getAppLanguage()) {
                is AppResult.Success -> result.value
                is AppResult.Failure -> AppLanguage.SYSTEM
            },
            appVersion = when (val result = getAppVersion()) {
                is AppResult.Success -> "${result.value.name} (${result.value.code})"
                is AppResult.Failure -> ""
            },
        ),
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** The account was refreshed since the tab turned "signed in": the stored data changing must not refresh again. */
    private var accountRefreshed = false

    /** How many times the tab came to the front; each one loads the balance again. */
    private val shown = MutableStateFlow(0)

    private val promotionChanges = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)

    /** Counts the changes made here: an answer to a question asked before one of them is out of date. */
    private var promotionSaves = 0

    init {
        viewModelScope.launch {
            observeTrackingEnabled().collect { result ->
                // Unreadable counts as off: nothing is sent then.
                val enabled = (result as? AppResult.Success)?.value == true
                _uiState.update { it.copy(shareUsage = enabled) }
            }
        }
        viewModelScope.launch {
            observeAuthState().collect { result ->
                val auth = when (result) {
                    is AppResult.Success -> result.value
                    is AppResult.Failure -> AuthState.LoggedOut
                }
                _uiState.update { it.copy(auth = auth) }
                if (auth is AuthState.LoggedIn && !accountRefreshed) {
                    accountRefreshed = true
                    refreshAccountInBackground()
                } else if (auth == AuthState.LoggedOut) {
                    accountRefreshed = false
                }
            }
        }
        val signedInUser = observeAuthState().map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId }
        fun flag(feature: AppFeature) = observeFeatureEnabled(feature).map { (it as? AppResult.Success)?.value == true }
        // The user whose balance is shown: signed in and the flag on.
        val creditUser = combine(signedInUser, flag(AppFeature.CREDIT_BALANCE)) { userId, enabled ->
            userId.takeIf { enabled }
        }.distinctUntilChanged()
        val balance = creditUser.flatMapLatest { userId ->
            if (userId == null) flowOf(null) else observeCreditBalance().map { (it as? AppResult.Success)?.value }
        }
        viewModelScope.launch {
            combine(signedInUser, flag(AppFeature.CREDIT_BALANCE), flag(AppFeature.TOPUP), balance) {
                    userId, hasBalance, hasTopUp, saved ->
                if (userId != null && (hasBalance || hasTopUp)) CreditRow(saved.takeIf { hasBalance }) else null
            }.collect { row -> _uiState.update { it.copy(credit = row) } }
        }
        val plan = observeKnownPlanTier().map { (it as? AppResult.Success)?.value }
        viewModelScope.launch {
            combine(signedInUser, flag(AppFeature.SUBSCRIPTION), plan) { userId, enabled, tier ->
                if (userId != null && enabled) SubscriptionRow(tier) else null
            }.collect { row -> _uiState.update { it.copy(subscription = row) } }
        }
        viewModelScope.launch {
            combine(signedInUser, flag(AppFeature.TOPUP), flag(AppFeature.SUBSCRIPTION)) { userId, topUp, plans ->
                userId != null && (topUp || plans)
            }.collect { shows -> _uiState.update { it.copy(showsPaymentHistory = shows) } }
        }
        // The user whose avatar is drawn: signed in and the flag on. Off: nothing is drawn or asked, the copy stays.
        val appearanceUser = combine(
            observeAuthState().map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId },
            observeFeatureEnabled(AppFeature.APPEARANCE).map { (it as? AppResult.Success)?.value == true },
        ) { userId, enabled -> userId.takeIf { enabled } }.distinctUntilChanged()
        viewModelScope.launch {
            appearanceUser
                .flatMapLatest { userId ->
                    if (userId == null) {
                        flowOf(null)
                    } else {
                        observeAppearance().map { result ->
                            val saved = (result as? AppResult.Success)?.value
                            AppearanceRow(saved?.avatarImageUrl, saved?.effective?.frameId)
                        }
                    }
                }
                .collect { row -> _uiState.update { it.copy(appearance = row) } }
        }
        // The user whose switch for promotional messages is shown: signed in and the flag on.
        val promotionsUser = combine(
            observeAuthState().map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId },
            observeFeatureEnabled(AppFeature.INAPP).map { (it as? AppResult.Success)?.value == true },
        ) { userId, enabled -> userId.takeIf { enabled } }.distinctUntilChanged()
        // Another user (or none) cancels what was running for the one before, so a late answer is dropped.
        viewModelScope.launch { promotionsUser.collectLatest { userId -> followPromotions(userId) } }
        viewModelScope.launch {
            combine(appearanceUser, shown) { userId, times -> userId to times }
                // A failure keeps the saved copy.
                .collect { (userId, times) -> if (userId != null && times > 0) refreshAppearance() }
        }
        viewModelScope.launch {
            combine(creditUser, shown) { userId, times -> userId to times }
                // A failure shows as the stale mark of the saved balance.
                .collect { (userId, times) -> if (userId != null && times > 0) refreshCredit() }
        }
    }

    private suspend fun followPromotions(userId: String?) {
        _uiState.update { it.copy(promotions = userId?.let { PromotionsRow() }) }
        if (userId == null) return
        coroutineScope {
            launch { shown.collectLatest { times -> if (times > 0) loadPromotions() } }
            promotionChanges.collect { savePromotions(it) }
        }
    }

    /** A failure keeps what is shown; the next time the tab comes to the front asks again. */
    private suspend fun loadPromotions() {
        val savesBefore = promotionSaves
        val result = getPromotionsEnabled()
        if (result is AppResult.Success && savesBefore == promotionSaves) {
            _uiState.update { it.copy(promotions = it.promotions?.copy(enabled = result.value)) }
        }
    }

    /** The switch already shows the new value; it goes back if the server does not take it. */
    private fun changePromotions(enabled: Boolean) {
        val row = _uiState.value.promotions ?: return
        if (row.enabled == null || row.enabled == enabled || row.isSaving) return
        promotionSaves++
        _uiState.update { it.copy(promotions = PromotionsRow(enabled, isSaving = true)) }
        promotionChanges.tryEmit(enabled)
    }

    private suspend fun savePromotions(enabled: Boolean) {
        val result = setPromotionsEnabled(enabled)
        _uiState.update {
            when (result) {
                is AppResult.Success -> it.copy(promotions = PromotionsRow(result.value))
                is AppResult.Failure -> it.copy(
                    promotions = PromotionsRow(!enabled),
                    message = UiMessage(R.string.profile_promotions_error),
                )
            }
        }
    }

    /** The stored name / email are shown meanwhile and kept on failure, so the result is not needed. */
    private fun refreshAccountInBackground() {
        viewModelScope.launch { refreshAccount() }
    }

    fun onAction(action: ProfileUiAction) {
        when (action) {
            ProfileUiAction.Login -> navigator.execute(NavRequest.Push(LoginNavKey(pending = null)))
            ProfileUiAction.OpenSessions -> navigator.execute(NavRequest.Push(SessionsNavKey))
            ProfileUiAction.OpenSubscription -> navigator.execute(NavRequest.Push(SubscriptionNavKey))
            ProfileUiAction.OpenPaymentHistory -> navigator.execute(NavRequest.Push(TransactionsNavKey))
            ProfileUiAction.OpenAppearance -> navigator.execute(NavRequest.Push(AppearanceNavKey))
            ProfileUiAction.Shown -> shown.update { it + 1 }
            ProfileUiAction.OpenCredit -> navigator.execute(NavRequest.Push(CreditNavKey))
            is ProfileUiAction.SetShareUsage -> setShareUsage(action.enabled)
            is ProfileUiAction.SetPromotions -> changePromotions(action.enabled)
            ProfileUiAction.OpenLanguagePicker -> _uiState.update { it.copy(showLanguagePicker = true) }
            is ProfileUiAction.SelectLanguage -> selectLanguage(action.language)
            ProfileUiAction.DismissLanguagePicker -> _uiState.update { it.copy(showLanguagePicker = false) }
            ProfileUiAction.Logout -> _uiState.update { it.copy(showLogoutConfirm = true) }
            ProfileUiAction.ConfirmLogout -> confirmLogout()
            ProfileUiAction.DismissLogout -> _uiState.update { it.copy(showLogoutConfirm = false) }
            ProfileUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    private fun setShareUsage(enabled: Boolean) {
        viewModelScope.launch {
            if (setTrackingEnabled(enabled) is AppResult.Failure) {
                _uiState.update { it.copy(message = UiMessage(R.string.profile_share_usage_error)) }
            }
        }
    }

    private fun selectLanguage(language: AppLanguage) {
        when (setAppLanguage(language)) {
            is AppResult.Success -> _uiState.update { it.copy(language = language, showLanguagePicker = false) }
            is AppResult.Failure -> _uiState.update {
                it.copy(showLanguagePicker = false, message = UiMessage(R.string.profile_language_error))
            }
        }
    }

    private fun confirmLogout() {
        _uiState.update { it.copy(showLogoutConfirm = false) }
        viewModelScope.launch {
            val result = logout()
            // The session is cleared first, so the tab is reset whatever else failed.
            navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
            if (result is AppResult.Failure) {
                _uiState.update { it.copy(message = UiMessage(R.string.profile_logout_error)) }
            }
        }
    }
}
