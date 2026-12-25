package com.khangtm.pokepoke.debugtool.featureflag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class FeatureFlagsUiState(val flags: List<FlagState> = emptyList())

internal sealed interface FeatureFlagsUiAction {
    data class Force(val name: String, val value: Boolean?) : FeatureFlagsUiAction
}

@HiltViewModel
internal class FeatureFlagsViewModel @Inject constructor(private val settings: FeatureFlagSettings) : ViewModel() {

    val uiState: StateFlow<FeatureFlagsUiState> = settings.flags
        .map { FeatureFlagsUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), FeatureFlagsUiState())

    fun onAction(action: FeatureFlagsUiAction) {
        when (action) {
            is FeatureFlagsUiAction.Force -> viewModelScope.launch { settings.force(action.name, action.value) }
        }
    }
}
