package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.AppUpdateStatus
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.DismissAppUpdateUseCase
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.ObserveAppUpdateStatusUseCase
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.RefreshAppConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lives with the activity: it asks for the configuration once when the app starts, without holding the UI back. */
@HiltViewModel
internal class AppUpdateViewModel @Inject constructor(
    observeStatus: ObserveAppUpdateStatusUseCase,
    refreshConfig: RefreshAppConfigUseCase,
    private val dismissUpdate: DismissAppUpdateUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUpdateUiState())
    val uiState: StateFlow<AppUpdateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeStatus().collect { result ->
                if (result is AppResult.Success) _uiState.value = result.value.toUiState()
            }
        }
        // A failure is ignored: the app keeps working, and a 426 still blocks it.
        viewModelScope.launch { refreshConfig() }
    }

    fun onAction(action: AppUpdateUiAction) {
        when (action) {
            AppUpdateUiAction.DismissBanner -> {
                val version = _uiState.value.availableVersion ?: return
                // Gone at once; if storing fails the banner only returns on the next start.
                _uiState.value = AppUpdateUiState()
                viewModelScope.launch { dismissUpdate(version) }
            }
        }
    }

    private fun AppUpdateStatus.toUiState(): AppUpdateUiState = when (this) {
        AppUpdateStatus.UpToDate -> AppUpdateUiState()
        is AppUpdateStatus.Available -> AppUpdateUiState(availableVersion = latestVersion, updateUrl = updateUrl)
        is AppUpdateStatus.Required -> AppUpdateUiState(isRequired = true, updateUrl = updateUrl)
    }
}
