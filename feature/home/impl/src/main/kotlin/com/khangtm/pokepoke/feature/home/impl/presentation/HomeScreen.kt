package com.khangtm.pokepoke.feature.home.impl.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.home.impl.presentation.components.ListContent
import com.khangtm.pokepoke.feature.home.impl.presentation.components.SearchContent
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.component.PokeSearchField
import com.khangtm.pokepoke.ui.designsystem.component.state.OfflineBanner
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.MessageEffect
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onAction: (HomeUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(HomeUiAction.MessageShown) },
    )
    BackHandler(enabled = state.search.isActive) { onAction(HomeUiAction.ClearSearch) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState, Modifier.padding(bottom = LocalShellOverlayPadding.current))
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PokeSearchField(
                query = state.search.query,
                onQueryChange = { onAction(HomeUiAction.QueryChanged(it)) },
                onSearch = { onAction(HomeUiAction.SubmitSearch) },
                onClear = { onAction(HomeUiAction.ClearSearch) },
                placeholder = stringResource(R.string.home_search_hint),
                modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
            )
            if (state.isOffline || state.search.isOfflineResult) OfflineBanner()
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (state.search.isActive) {
                    SearchContent(state.search, onAction)
                } else {
                    ListContent(state, onAction)
                }
            }
        }
    }
}
