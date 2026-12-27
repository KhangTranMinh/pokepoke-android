package com.khangtm.pokepoke.ui.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/** The `themeId` of the enclosing [PokeTheme], so a nested one keeps it. */
val LocalPokeThemeId = staticCompositionLocalOf<String?> { null }

/**
 * App theme: Material 3, fixed colors (no dynamic color), light / dark follows the system by default. [themeId] picks a
 * theme by Pokémon type ([PokeTypeTheme]); null or unknown is the default. Nested themes inherit it.
 */
@Composable
fun PokeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeId: String? = LocalPokeThemeId.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPokeThemeId provides themeId,
        LocalCreditGold provides if (darkTheme) DarkCreditGold else LightCreditGold,
        LocalCreditGain provides if (darkTheme) DarkCreditGain else LightCreditGain,
    ) {
        MaterialTheme(
            colorScheme = pokeColorScheme(themeId, darkTheme),
            typography = PokeTypography,
            shapes = PokeShapes,
            content = content,
        )
    }
}
