package com.khangtm.pokepoke.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class AppThemeViewModel @Inject constructor(observeThemeId: ObserveThemeIdUseCase) : ViewModel() {

    private val _theme = MutableStateFlow<AppTheme?>(null)

    /** Null until the saved theme is read: the splash screen stays meanwhile. */
    val theme: StateFlow<AppTheme?> = _theme.asStateFlow()

    init {
        viewModelScope.launch {
            observeThemeId().collect { _theme.value = AppTheme((it as? AppResult.Success)?.value) }
        }
        // A storage that does not answer must not keep the app behind the splash screen.
        viewModelScope.launch {
            delay(MAX_WAIT_MILLIS)
            _theme.update { it ?: AppTheme(null) }
        }
    }

    private companion object {
        const val MAX_WAIT_MILLIS = 500L
    }
}
