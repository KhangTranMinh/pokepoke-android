package com.khangtm.pokepoke.ui.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val PokeLightColorScheme: ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightBackground,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

val PokeDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkBackground,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)

/**
 * The scheme of [themeId]; null or unknown gives [PokeLightColorScheme] / [PokeDarkColorScheme] themselves. A type theme
 * changes the primary roles and tints the surfaces with its accent, as the default surfaces are tinted with the brand
 * colour; secondary, tertiary and error stay.
 */
fun pokeColorScheme(themeId: String?, darkTheme: Boolean): ColorScheme {
    val theme = PokeTypeTheme.of(themeId)
    return when {
        theme == null -> if (darkTheme) PokeDarkColorScheme else PokeLightColorScheme
        // The dark scheme's inverse surface is light: the light accent, a shade deeper to stay readable on it.
        darkTheme -> PokeDarkColorScheme.accented(theme.dark, lerp(theme.light.primary, Color.Black, 0.1f), DarkTint)
        else -> PokeLightColorScheme.accented(theme.light, theme.dark.primary, LightTint)
    }
}

/** A neutral colour and how much of the accent is mixed into it. */
private class Tone(private val neutral: Color, private val amount: Float) {
    fun of(accent: Color): Color = lerp(neutral, accent, amount)
}

private class Tint(
    val background: Tone,
    val onBackground: Tone,
    val surfaceVariant: Tone,
    val onSurfaceVariant: Tone,
    val outline: Tone,
    val outlineVariant: Tone,
    val lowest: Tone,
    val low: Tone,
    val container: Tone,
    val high: Tone,
    val highest: Tone,
)

private val LightTint = Color.White.let { white ->
    Tint(
        background = Tone(white, 0.035f),
        onBackground = Tone(Color(0xFF1C1B1F), 0.12f),
        surfaceVariant = Tone(white, 0.15f),
        onSurfaceVariant = Tone(Color(0xFF46464A), 0.18f),
        outline = Tone(Color(0xFF77767A), 0.2f),
        outlineVariant = Tone(white, 0.28f),
        lowest = Tone(white, 0f),
        low = Tone(white, 0.06f),
        container = Tone(white, 0.085f),
        high = Tone(white, 0.11f),
        highest = Tone(white, 0.13f),
    )
}

private val DarkTint = Color(0xFF111113).let { black ->
    Tint(
        background = Tone(black, 0.035f),
        onBackground = Tone(Color(0xFFE4E2E6), 0.12f),
        surfaceVariant = Tone(black, 0.27f),
        onSurfaceVariant = Tone(Color(0xFFC8C6CA), 0.2f),
        outline = Tone(Color(0xFF919094), 0.2f),
        outlineVariant = Tone(black, 0.27f),
        lowest = Tone(Color(0xFF0B0B0D), 0.02f),
        low = Tone(black, 0.065f),
        container = Tone(black, 0.085f),
        high = Tone(black, 0.125f),
        highest = Tone(black, 0.17f),
    )
}

private fun ColorScheme.accented(accent: PokeTypeTheme.Accent, inverse: Color, tint: Tint): ColorScheme {
    val hue = accent.primary
    return copy(
        primary = hue,
        onPrimary = accent.onPrimary,
        primaryContainer = accent.container,
        onPrimaryContainer = accent.onContainer,
        inversePrimary = inverse,
        surfaceTint = hue,
        background = tint.background.of(hue),
        onBackground = tint.onBackground.of(hue),
        surface = tint.background.of(hue),
        onSurface = tint.onBackground.of(hue),
        surfaceVariant = tint.surfaceVariant.of(hue),
        onSurfaceVariant = tint.onSurfaceVariant.of(hue),
        outline = tint.outline.of(hue),
        outlineVariant = tint.outlineVariant.of(hue),
        surfaceContainerLowest = tint.lowest.of(hue),
        surfaceContainerLow = tint.low.of(hue),
        surfaceContainer = tint.container.of(hue),
        surfaceContainerHigh = tint.high.of(hue),
        surfaceContainerHighest = tint.highest.of(hue),
    )
}
