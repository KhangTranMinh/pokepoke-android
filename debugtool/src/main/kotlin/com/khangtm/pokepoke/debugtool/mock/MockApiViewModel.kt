package com.khangtm.pokepoke.debugtool.mock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class MockRouteState(val id: String, val scenarios: List<String>, val selected: String)

internal data class MockApiUiState(val enabled: Boolean = false, val routes: List<MockRouteState> = emptyList())

internal sealed interface MockApiUiAction {
    data class SetEnabled(val enabled: Boolean) : MockApiUiAction
    data class SelectScenario(val routeId: String, val scenario: String) : MockApiUiAction
}

internal fun MockConfig.toUiState(routes: List<MockRoute> = MOCK_ROUTES) = MockApiUiState(
    enabled = enabled,
    routes = routes.map { route ->
        MockRouteState(route.id, route.scenarios.map { it.id }, route.scenario(scenarios[route.id]).id)
    },
)

@HiltViewModel
internal class MockApiViewModel(private val settings: MockSettings, routes: List<MockRoute>) : ViewModel() {

    @Inject
    constructor(settings: MockSettings) : this(settings, MOCK_ROUTES)

    val uiState: StateFlow<MockApiUiState> = settings.config
        .map { it.toUiState(routes) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), MockApiUiState())

    fun onAction(action: MockApiUiAction) {
        viewModelScope.launch {
            when (action) {
                is MockApiUiAction.SetEnabled -> settings.setEnabled(action.enabled)
                is MockApiUiAction.SelectScenario -> settings.setScenario(action.routeId, action.scenario)
            }
        }
    }
}
