package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.appearance.impl.presentation.components.AvatarHeader
import com.khangtm.pokepoke.feature.appearance.impl.presentation.components.FrameList
import com.khangtm.pokepoke.feature.appearance.impl.presentation.components.PlanRequiredDialog
import com.khangtm.pokepoke.feature.appearance.impl.presentation.components.ThemeList
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.MessageEffect
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun AppearanceScreen(
    state: AppearanceUiState,
    onAction: (AppearanceUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(state.message, snackbarHostState) { onAction(AppearanceUiAction.MessageShown) }
    state.planRequired?.let { PlanRequiredDialog(it, onAction) }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.appearance_title),
                onBack = { onAction(AppearanceUiAction.Back) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when (val content = state.content) {
                AppearanceContent.Loading -> LoadingState()
                is AppearanceContent.Error -> ErrorState(
                    error = content.error,
                    onRetry = { onAction(AppearanceUiAction.Retry) },
                )
                is AppearanceContent.Ready -> Column(
                    modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(PokeSpacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
                ) {
                    AvatarHeader(content, state.name, state.isSaving, onAction)
                    FrameList(content, state.name, state.isSaving, onAction)
                    ThemeList(content, state.isSaving, onAction)
                }
            }
        }
    }
}
