package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.main.api.ShellOverlay
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.components.ChatbotButton

/** The chatbot button of the four tabs (docs/design/screens.md §7f). */
internal object ChatbotShellOverlay : ShellOverlay {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        ChatbotButtonOverlay(isNavigationBarVisible)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChatbotButtonOverlay(
    isNavigationBarVisible: Boolean,
    viewModel: ChatbotButtonViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // While the flag is off nothing is emitted, so the lists keep no room for a button.
    if (state.isEnabled) {
        ChatbotButton(
            isShown = isNavigationBarVisible && state.isAtTabRoot && !WindowInsets.isImeVisible,
            onClick = viewModel::open,
        )
    }
}
