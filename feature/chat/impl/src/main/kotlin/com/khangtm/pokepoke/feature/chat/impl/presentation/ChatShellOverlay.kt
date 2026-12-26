package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.main.api.ShellOverlay
import com.khangtm.pokepoke.feature.chat.impl.presentation.components.ChatButton

/** The chat button of the four tabs (docs/design/screens.md §7f). */
internal object ChatShellOverlay : ShellOverlay {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        ChatButtonOverlay(isNavigationBarVisible)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChatButtonOverlay(
    isNavigationBarVisible: Boolean,
    viewModel: ChatButtonViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // While the flag is off nothing is emitted, so the lists keep no room for a button.
    if (state.isEnabled) {
        ChatButton(
            isShown = isNavigationBarVisible && state.isAtTabRoot && !WindowInsets.isImeVisible,
            onClick = viewModel::open,
        )
    }
}
