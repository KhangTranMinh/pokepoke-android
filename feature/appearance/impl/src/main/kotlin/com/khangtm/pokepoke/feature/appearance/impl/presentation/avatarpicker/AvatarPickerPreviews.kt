package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

internal val pickerPreviewState = AvatarPickerUiState(
    content = PickerContent.Items(
        listOf("bulbasaur", "ivysaur", "venusaur", "charmander").mapIndexed { index, name ->
            PokemonSummary(index + 1, name, "", "")
        },
        isSearch = false,
    ),
)

@PreviewLightDark
@Composable
private fun PickerPreview() = PokeTheme { AvatarPickerScreen(pickerPreviewState, onAction = {}, onPick = {}, onClose = {}) }
