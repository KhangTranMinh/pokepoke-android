package com.khangtm.pokepoke.feature.details.impl.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.feature.details.impl.presentation.components.DetailsContent
import com.khangtm.pokepoke.feature.details.impl.presentation.components.FavouriteButton
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.state.LoadState
import com.khangtm.pokepoke.ui.state.MessageEffect

@Composable
internal fun DetailsScreen(
    state: DetailsUiState,
    onAction: (DetailsUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(DetailsUiAction.MessageShown) },
    )

    val content = state.content
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = (content as? LoadState.Content)?.data?.summary?.name?.let(PokemonFormat::displayName).orEmpty(),
                onBack = { onAction(DetailsUiAction.Back) },
                actions = {
                    // Only once the Pokémon is loaded: toggling an id that was never loaded has nothing to show.
                    if (content is LoadState.Content) {
                        FavouriteButton(state.isFavourite) { onAction(DetailsUiAction.ToggleFavourite) }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (content) {
                LoadState.Loading -> LoadingState()
                is LoadState.Error -> ErrorState(error = content.error, onRetry = { onAction(DetailsUiAction.Retry) })
                is LoadState.Content -> DetailsContent(content.data, content.isOffline, onAction)
            }
        }
    }
}
