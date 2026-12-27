package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.collection_host.CollectionHostApi
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageCollectionHostApi
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageScreenViews
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.PageSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The app side of the collection page (`docs/host-api.md` of the cross-platform repository). */
@HiltViewModel
internal class CollectionViewModel @Inject constructor(
    sendHostRequest: SendHostRequestUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    trackEvent: TrackEventUseCase,
    observeThemeId: ObserveThemeIdUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    /** The page calls it from a scope of its own, which ends when the page is closed. */
    val hostApi: CollectionHostApi = PageCollectionHostApi(sendHostRequest)

    private val _uiState = MutableStateFlow(CollectionUiState())
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    private val screenViews = PageScreenViews(trackEvent, navigator, CollectionNavKey, setOf("collection"))

    init {
        val session = PageSession(observeAuthState, navigator, CollectionNavKey)
        viewModelScope.launch { session.closeWhenLost() }
        viewModelScope.launch { screenViews.forgetWhenCovered() }
        viewModelScope.launch {
            observeThemeId().collect { result ->
                _uiState.update { it.copy(themeId = (result as? AppResult.Success)?.value) }
            }
        }
    }

    fun onAction(action: CollectionUiAction) {
        when (action) {
            // Only while on top: a second tap must not pop the screen below.
            CollectionUiAction.Close -> if (navigator.backStack.lastOrNull() == CollectionNavKey) navigator.goBack()
            is CollectionUiAction.ScreenViewed -> viewModelScope.launch { screenViews.record(action.screen) }
        }
    }
}
