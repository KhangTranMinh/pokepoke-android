package com.khangtm.pokepoke.ui.designsystem.component.state

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.ui.designsystem.component.PokeSampleSurface
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.state.LoadMoreState

// Sample content shared by the @Preview functions below and by the screenshot tests.
// Texts here are preview data only, not app UI.

@Composable
internal fun SizedSample(height: Dp, content: @Composable () -> Unit) {
    PokeSampleSurface {
        Column(Modifier.height(height)) { content() }
    }
}

@Composable
internal fun LoadingStateSample() = SizedSample(160.dp) { LoadingState() }

@Composable
internal fun ErrorStateSample(error: AppError) = SizedSample(360.dp) { ErrorState(error = error, onRetry = {}) }

@Composable
internal fun EmptyStateSample() {
    SizedSample(420.dp) {
        EmptyState(
            title = "Nothing here yet",
            message = "Add a Pokémon to see it in this list.",
            icon = PokeIcons.FavouriteSelected,
            actionText = "Browse",
            onAction = {},
        )
    }
}

@Composable
internal fun EmptyStateMinimalSample() = SizedSample(160.dp) { EmptyState(title = "Select a Pokémon") }

@Composable
internal fun OfflineBannerSample() = PokeSampleSurface { OfflineBanner() }

@Composable
internal fun LoadMoreFooterSample() {
    PokeSampleSurface {
        LoadMoreFooter(state = LoadMoreState.Loading, onRetry = {})
        LoadMoreFooter(state = LoadMoreState.Error(AppError.NoConnection), onRetry = {})
    }
}

@PreviewLightDark
@Composable
private fun LoadingStatePreview() = PokeTheme { LoadingStateSample() }

@PreviewLightDark
@Composable
private fun ErrorStatePreview() = PokeTheme { ErrorStateSample(AppError.NoConnection) }

@PreviewLightDark
@Composable
private fun EmptyStatePreview() = PokeTheme { EmptyStateSample() }

@PreviewLightDark
@Composable
private fun OfflineBannerPreview() = PokeTheme { OfflineBannerSample() }

@PreviewLightDark
@Composable
private fun LoadMoreFooterPreview() = PokeTheme { LoadMoreFooterSample() }
