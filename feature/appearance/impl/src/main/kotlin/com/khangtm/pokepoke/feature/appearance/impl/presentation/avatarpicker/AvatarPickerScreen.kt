package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker.components.PickerGrid
import com.khangtm.pokepoke.ui.designsystem.component.PokeSearchField
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun AvatarPickerScreen(
    state: AvatarPickerUiState,
    onAction: (AvatarPickerUiAction) -> Unit,
    onPick: (Int?) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.appearance_pick_avatar),
                onBack = onClose,
                navigationIcon = PokeIcons.Close,
                navigationContentDescription = stringResource(R.string.appearance_close),
                actions = {
                    TextButton(onClick = { onPick(null) }) { Text(stringResource(R.string.appearance_no_avatar)) }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PokeSearchField(
                query = state.query,
                onQueryChange = { onAction(AvatarPickerUiAction.QueryChanged(it)) },
                onSearch = { onAction(AvatarPickerUiAction.SubmitSearch) },
                onClear = { onAction(AvatarPickerUiAction.ClearSearch) },
                placeholder = stringResource(R.string.appearance_search_hint),
                modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (val content = state.content) {
                    PickerContent.Loading -> LoadingState()
                    is PickerContent.Error -> ErrorState(
                        error = content.error,
                        onRetry = { onAction(AvatarPickerUiAction.Retry) },
                    )
                    PickerContent.NotFound -> EmptyState(stringResource(R.string.appearance_no_results))
                    is PickerContent.Items -> PickerGrid(content, state.loadMore, onAction, onPick)
                }
            }
        }
    }
}
