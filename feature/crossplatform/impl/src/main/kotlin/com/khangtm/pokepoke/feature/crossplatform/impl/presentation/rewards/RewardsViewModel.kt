package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageHostApi
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.ui.common.UiMessage
import com.khangtm.pokepoke.ui.translation.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The app side of the reward shop page (`docs/host-api.md` of the cross-platform repository). */
@HiltViewModel(assistedFactory = RewardsViewModel.Factory::class)
internal class RewardsViewModel @AssistedInject constructor(
    sendHostRequest: SendHostRequestUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val updateCreditBalance: UpdateCreditBalanceUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    private val trackEvent: TrackEventUseCase,
    private val navigator: Navigator,
    @Assisted private val key: RewardsNavKey,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(key: RewardsNavKey): RewardsViewModel
    }

    /** The page calls it from its own composition scope: leaving the screen cancels the request. */
    val hostApi: HostApi = PageHostApi(sendHostRequest)

    private val _uiState = MutableStateFlow(RewardsUiState(startPath = key.startPath))
    val uiState: StateFlow<RewardsUiState> = _uiState.asStateFlow()

    /** The user the page was opened by, and the one signed in now. */
    private var openedBy: String? = null
    private var signedInAs: String? = null

    /** The page reports its screen again when its Activity is recreated: recorded only when it changes. */
    private var viewedScreen: String? = null

    init {
        // Signed out (the backend ended the session) or another user: the page belongs to nobody any more. Acted on
        // only while on top, and again when another screen above it goes away.
        viewModelScope.launch {
            val userIds = observeAuthState()
                .map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId }
                .onEach { userId ->
                    if (openedBy == null) openedBy = userId
                    signedInAs = userId
                }
            combine(userIds, snapshotFlow { navigator.backStack.lastOrNull() }) { userId, top ->
                top == key && (userId == null || userId != openedBy)
            }.first { it }
            navigator.execute(NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(key))))
        }
        // Back from a screen above, the page is a new one to the user: its screen is recorded again.
        viewModelScope.launch {
            snapshotFlow { navigator.backStack.lastOrNull() }.collect { top ->
                if (top != key) viewedScreen = null
            }
        }
        // Closed by any way (close button, system back, deeplink): an order cancelled half way may have spent credit
        // without the page saying so. The load outlives this ViewModel, which goes away with the screen.
        viewModelScope.launch {
            snapshotFlow { key in navigator.backStack }.first { !it }
            withContext(NonCancellable) { refreshCredit() }
        }
    }

    fun onAction(action: RewardsUiAction) {
        when (action) {
            // Only while on top: a second tap must not pop the screen below.
            RewardsUiAction.Close -> if (isOnTop()) navigator.goBack()
            RewardsUiAction.OpenTopup -> if (isOnTop()) openTopup()
            is RewardsUiAction.CreditChanged -> saveBalance(action.balance)
            is RewardsUiAction.ScreenViewed -> onScreenViewed(action.screen)
            RewardsUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    private fun openTopup() {
        val target = topupTarget()
        if (target != null) {
            navigator.execute(NavRequest.Push(target))
        } else {
            // The page always draws its button: it cannot be told to hide it.
            _uiState.update { it.copy(message = UiMessage(R.string.rewards_topup_unavailable)) }
        }
    }

    /** T49: the store key while the `topup` flag is on. There is no top-up screen yet. */
    private fun topupTarget(): NavKey? = null

    /** Only for the user who opened the page: the balance of an answer for someone else is not saved. */
    private fun saveBalance(balance: Int) {
        if (signedInAs == null || signedInAs != openedBy) return
        viewModelScope.launch { updateCreditBalance(balance) }
    }

    private fun onScreenViewed(screen: String) {
        if (screen !in PAGE_SCREENS || screen == viewedScreen) return
        viewedScreen = screen
        viewModelScope.launch { trackEvent(AnalyticsEvent("screen_viewed", mapOf("screen" to screen))) }
    }

    private fun isOnTop(): Boolean = navigator.backStack.lastOrNull() == key

    private companion object {
        /** The names the page may report (backend `docs/api.md` §15.3). Anything else is dropped. */
        private val PAGE_SCREENS = setOf("rewards", "cart")
    }
}
