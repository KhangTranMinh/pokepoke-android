package com.khangtm.pokepoke.feature.featureflag.impl.presentation

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.ConsumeFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.ObserveFeaturePausedUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.common.UiMessage
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Leaves the top screen when its flag is (or turns) off, and carries the "paused" notice to the screen. */
@HiltViewModel
internal class FeatureGateViewModel @Inject constructor(
    private val observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    private val observeFeaturePaused: ObserveFeaturePausedUseCase,
    private val reportFeaturePaused: ReportFeaturePausedUseCase,
    private val consumeFeaturePaused: ConsumeFeaturePausedUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeatureGateUiState())
    val uiState: StateFlow<FeatureGateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeFeaturePaused().collect { result ->
                val pending = (result as? AppResult.Success)?.value == true
                _uiState.update { it.copy(message = if (pending) UiMessage(R.string.featureflag_paused) else null) }
            }
        }
        viewModelScope.launch {
            // The size too: two equal keys on top of each other are two screens.
            snapshotFlow { navigator.backStack.lastOrNull() to navigator.backStack.size }.collectLatest { (top, _) ->
                val gated = top as? FeatureGated ?: return@collectLatest
                val features = gated.alternativeFeatures + gated.feature
                combine(features.map { observeFeatureEnabled(it) }) { flags ->
                    flags.all { (it as? AppResult.Success)?.value == false }
                }.first { allOff -> allOff }
                reportFeaturePaused()
                if (!navigator.goBack()) navigator.execute(NavRequest.ResetTo(listOf(HomeNavKey)))
            }
        }
    }

    fun onAction(action: FeatureGateUiAction) {
        when (action) {
            FeatureGateUiAction.MessageShown -> viewModelScope.launch { consumeFeaturePaused() }
        }
    }
}
