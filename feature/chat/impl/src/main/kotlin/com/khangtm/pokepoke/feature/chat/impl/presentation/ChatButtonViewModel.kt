package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The floating button. Signing in is left to the auth interceptor, which goes on to the chat afterwards. */
@HiltViewModel
internal class ChatButtonViewModel @Inject constructor(
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatButtonUiState(isAtTabRoot = isAtTabRoot()))
    val uiState: StateFlow<ChatButtonUiState> = _uiState.asStateFlow()

    /** Active from a tap until the stack moves: a second tap must not open the chat twice. */
    private var opening: Job? = null

    init {
        viewModelScope.launch {
            observeFeatureEnabled(AppFeature.CHATBOT).collect { result ->
                val enabled = (result as? AppResult.Success)?.value == true
                // A request the flag gate turned away moves nothing: do not wait for it any longer.
                if (!enabled) opening?.cancel()
                _uiState.update { it.copy(isEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            snapshotFlow { isAtTabRoot() }.collect { atRoot -> _uiState.update { it.copy(isAtTabRoot = atRoot) } }
        }
    }

    fun open() {
        if (opening?.isActive == true || !isAtTabRoot()) return
        val stack = navigator.backStack.toList()
        navigator.execute(NavRequest.Push(ChatNavKey))
        opening = viewModelScope.launch {
            snapshotFlow { navigator.backStack.toList() }.first { it != stack }
        }
    }

    /** With one key on the stack the top is the tab itself; the shell says whether the tabs are shown at all. */
    private fun isAtTabRoot(): Boolean = navigator.backStack.size == 1
}
