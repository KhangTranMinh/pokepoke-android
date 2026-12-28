package com.khangtm.pokepoke.ui.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Green means credit came in: readable as text on every surface of every theme, and it does not follow the theme. */
internal val LightCreditGain = Color(0xFF1B6B2F)
internal val DarkCreditGain = Color(0xFF7ED992)

/** Set by [PokeTheme], like [LocalCreditGold]. */
internal val LocalCreditGain = staticCompositionLocalOf { LightCreditGain }

/** The colour of a gained amount of credit. Spent credit is neutral; red is for failures only. */
val creditGain: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCreditGain.current
