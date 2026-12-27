package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun ChatbotRoute(
    modifier: Modifier = Modifier,
    viewModel: ChatbotViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Read again on every return: the setting can change while the app is in the background.
    val resolver = LocalContext.current.contentResolver
    LifecycleResumeEffect(viewModel) {
        val scale = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        viewModel.onAction(ChatbotUiAction.AnimationsAllowed(scale != 0f))
        onPauseOrDispose {}
    }
    ChatbotScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}
