package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.appupdate.impl.platform.openUpdateUrl
import com.khangtm.pokepoke.ui.designsystem.PokeTheme

/**
 * Wraps the whole app (`:app`, `MainActivity`): shows [content], with the "update available" banner above it when
 * there is one, or only the blocking "please update" screen (docs/design/screens.md §1.4).
 */
@Composable
fun AppUpdateRoute(content: @Composable () -> Unit) {
    AppUpdateRoute(viewModel = hiltViewModel(), content = content)
}

@Composable
private fun AppUpdateRoute(viewModel: AppUpdateViewModel, content: @Composable () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    PokeTheme {
        AppUpdateScreen(
            state = state,
            onAction = viewModel::onAction,
            onUpdate = { url -> openUpdateUrl(context, url) },
            content = content,
        )
    }
}
