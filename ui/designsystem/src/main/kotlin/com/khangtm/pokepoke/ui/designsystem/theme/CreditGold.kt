package com.khangtm.pokepoke.ui.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Gold means credit: at least 3:1 on every surface of every theme, and it does not follow the theme colour. */
internal val LightCreditGold = Color(0xFFA87200)
internal val DarkCreditGold = Color(0xFFFFC72C)

/** Set by [PokeTheme] from its own light / dark, which can differ from the system's. */
internal val LocalCreditGold = staticCompositionLocalOf { LightCreditGold }

/** For components that take an icon and a tint; prefer [CreditIcon]. */
val creditGold: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalCreditGold.current
