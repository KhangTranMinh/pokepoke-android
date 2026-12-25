package com.khangtm.pokepoke.feature.explore.impl.presentation.explore

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCase
import com.khangtm.pokepoke.ui.common.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The Explore tab calls no API. Signing in is left to the auth interceptor of the screen a card opens. */
@HiltViewModel
internal class ExploreViewModel @Inject constructor(
    observeExploreCards: ObserveExploreCardsUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var cards: List<ExploreCard> = emptyList()

    /** Active from a tap until the stack moves: the interceptors take a while and a second tap must not open twice. */
    private var opening: Job? = null

    init {
        viewModelScope.launch {
            observeExploreCards().collect { result ->
                cards = (result as? AppResult.Success)?.value.orEmpty()
                _uiState.update { it.copy(cards = cards.map(ExploreCard::toUiState)) }
            }
        }
        viewModelScope.launch {
            observeAuthState().collect { result ->
                val loggedIn = (result as? AppResult.Success)?.value is AuthState.LoggedIn
                _uiState.update { it.copy(showsLoginHint = !loggedIn) }
            }
        }
    }

    fun onAction(action: ExploreUiAction) {
        when (action) {
            is ExploreUiAction.CardClicked -> open(action.id)
        }
    }

    private fun open(id: String) {
        if (opening?.isActive == true || navigator.backStack.lastOrNull() != ExploreNavKey) return
        val card = cards.firstOrNull { it.id == id } ?: return
        navigator.execute(NavRequest.Push(card.target))
        opening = viewModelScope.launch {
            snapshotFlow { navigator.backStack.lastOrNull() }.first { it != ExploreNavKey }
        }
    }
}

private fun ExploreCard.toUiState() = ExploreCardUiState(
    id = id,
    title = UiText.Res(title),
    description = UiText.Res(description),
    actionLabel = UiText.Res(actionLabel),
    illustration = illustration,
)
