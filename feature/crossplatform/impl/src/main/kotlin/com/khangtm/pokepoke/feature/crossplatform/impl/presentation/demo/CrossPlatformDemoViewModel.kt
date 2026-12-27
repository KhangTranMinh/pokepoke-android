package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageHostApi
import com.khangtm.pokepoke.rewards.HostApi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class CrossPlatformDemoViewModel @Inject constructor(
    sendHostRequest: SendHostRequestUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val updateCreditBalance: UpdateCreditBalanceUseCase,
    private val trackEvent: TrackEventUseCase,
    observeThemeId: ObserveThemeIdUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    /** The page calls it from its own composition scope: leaving the screen cancels the request. */
    val hostApi: HostApi = PageHostApi(sendHostRequest)

    private val _uiState = MutableStateFlow(CrossPlatformDemoUiState())
    val uiState: StateFlow<CrossPlatformDemoUiState> = _uiState.asStateFlow()

    /** The page reports its screen again each time it is composed (rotation): recorded only when it changes. */
    private var viewedScreen: String? = null

    init {
        viewModelScope.launch {
            observeThemeId().collect { result ->
                _uiState.update { it.copy(themeId = (result as? AppResult.Success)?.value) }
            }
        }
        // Signed out (the backend ended the session) or another user: the page belongs to nobody any more.
        viewModelScope.launch {
            var openedBy: String? = null
            observeAuthState()
                .map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId }
                .first { userId ->
                    if (openedBy == null) openedBy = userId
                    userId == null || userId != openedBy
                }
            if (isOnTop()) {
                navigator.execute(
                    NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(CrossPlatformDemoNavKey))),
                )
            }
        }
    }

    fun onAction(action: CrossPlatformDemoUiAction) {
        when (action) {
            // Only while on top: a second tap must not pop the screen below.
            CrossPlatformDemoUiAction.Close -> if (isOnTop()) navigator.goBack()
            // There is no top-up screen yet, and the page has no button for it yet.
            CrossPlatformDemoUiAction.OpenTopup -> Unit
            is CrossPlatformDemoUiAction.CreditChanged ->
                viewModelScope.launch { updateCreditBalance(action.balance) }
            is CrossPlatformDemoUiAction.ScreenViewed -> onScreenViewed(action.screen)
        }
    }

    private fun onScreenViewed(screen: String) {
        if (screen !in PAGE_SCREENS || screen == viewedScreen) return
        viewedScreen = screen
        viewModelScope.launch { trackEvent(AnalyticsEvent("screen_viewed", mapOf("screen" to screen))) }
    }

    private fun isOnTop(): Boolean = navigator.backStack.lastOrNull() == CrossPlatformDemoNavKey

    private companion object {
        /** The names the page may report (backend `docs/api.md` §15.3). Anything else is dropped. */
        private val PAGE_SCREENS = setOf("rewards", "cart")
    }
}
