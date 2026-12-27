package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.pokemonTypeLabelRes
import com.khangtm.pokepoke.ui.designsystem.theme.pokeColorScheme
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceContent
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceUiAction

@Composable
internal fun ThemeList(
    content: AppearanceContent.Ready,
    isSaving: Boolean,
    onAction: (AppearanceUiAction) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.appearance_themes),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        content.themes.forEach { theme ->
            ChoiceRow(
                choice = theme,
                name = theme.id?.let { stringResource(pokemonTypeLabelRes(it)) }
                    ?: stringResource(R.string.appearance_theme_default),
                isEnabled = !isSaving && !theme.isCurrent && (!theme.isLocked || content.canSubscribe),
                onClick = { onAction(AppearanceUiAction.PickTheme(theme.id)) },
            ) {
                ThemeSample(theme.id)
            }
        }
    }
}

/** The two main colours of a theme, in the light or dark of the screen. Decorative: the row has the name. */
@Composable
private fun ThemeSample(themeId: String?) {
    val colors = pokeColorScheme(themeId, darkTheme = MaterialTheme.colorScheme.background.luminance() < DARK_BELOW)
    Box(
        Modifier.size(SampleSize)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .padding(3.dp)
            .background(colors.primaryContainer, CircleShape)
            .padding(8.dp)
            .background(colors.primary, CircleShape),
    )
}

private const val DARK_BELOW = 0.5f
private val SampleSize = 40.dp
