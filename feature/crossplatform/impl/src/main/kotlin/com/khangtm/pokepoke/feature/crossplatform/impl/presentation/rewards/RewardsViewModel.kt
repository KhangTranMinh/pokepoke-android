package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageHostApi
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageScreenViews
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageSession
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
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
import kotlinx.coroutines.flow.first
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
    trackEvent: TrackEventUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observeThemeId: ObserveThemeIdUseCase,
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

    /** The `topup` flag: the Shop can be opened. */
    private var isTopupEnabled = false

    private val session = PageSession(observeAuthState, navigator, key)
    private val screenViews = PageScreenViews(trackEvent, navigator, key, PAGE_SCREENS)

    init {
        viewModelScope.launch { session.closeWhenLost() }
        viewModelScope.launch { screenViews.forgetWhenCovered() }
        viewModelScope.launch {
            observeThemeId().collect { result ->
                _uiState.update { it.copy(themeId = (result as? AppResult.Success)?.value) }
            }
        }
        viewModelScope.launch {
            observeFeatureEnabled(AppFeature.TOPUP).collect { isTopupEnabled = (it as? AppResult.Success)?.value == true }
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
            is RewardsUiAction.ScreenViewed -> viewModelScope.launch { screenViews.record(action.screen) }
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

    private fun topupTarget(): NavKey? = CreditNavKey.takeIf { isTopupEnabled }

    /** Only for the user who opened the page: the balance of an answer for someone else is not saved. */
    private fun saveBalance(balance: Int) {
        if (!session.isOwnerSignedIn) return
        viewModelScope.launch { updateCreditBalance(balance) }
    }

    private fun isOnTop(): Boolean = navigator.backStack.lastOrNull() == key

    private companion object {
        /** The names the page may report (backend `docs/api.md` §15.3). Anything else is dropped. */
        private val PAGE_SCREENS = setOf("rewards", "cart")
    }
}
