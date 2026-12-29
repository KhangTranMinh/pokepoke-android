package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.khangtm.pokepoke.collection_host.CollectionColors
import com.khangtm.pokepoke.rewards.RewardsPageColors
import com.khangtm.pokepoke.ui.designsystem.theme.creditGold

/**
 * The colours of the app as the two pages take them (`docs/host-api.md` of the cross-platform repository, "Màu"): the
 * one mapping from a [ColorScheme] to their twelve roles, each `0xRRGGBB`. The libraries have no palette of their own.
 */
internal data class PageColors(
    val background: Int,
    val surface: Int,
    val inset: Int,
    val text: Int,
    val muted: Int,
    val outline: Int,
    val accent: Int,
    val onAccent: Int,
    val container: Int,
    val onContainer: Int,
    val gold: Int,
    val error: Int,
) {
    fun toRewards() = RewardsPageColors(
        background = background, surface = surface, inset = inset, text = text, muted = muted, outline = outline,
        accent = accent, onAccent = onAccent, container = container, onContainer = onContainer, gold = gold,
        error = error,
    )

    fun toCollection() = CollectionColors(
        background = background, surface = surface, inset = inset, text = text, muted = muted, outline = outline,
        accent = accent, onAccent = onAccent, container = container, onContainer = onContainer, gold = gold,
        error = error,
    )
}

/** A card of a page is a step away from the background, the other way in the dark; so is what lies behind a picture. */
internal fun pageColors(scheme: ColorScheme, gold: Color, darkTheme: Boolean) = PageColors(
    background = scheme.background.rgb(),
    surface = (if (darkTheme) scheme.surfaceContainer else scheme.surfaceContainerLowest).rgb(),
    inset = (if (darkTheme) scheme.surfaceContainerHigh else scheme.surfaceContainer).rgb(),
    text = scheme.onSurface.rgb(),
    muted = scheme.onSurfaceVariant.rgb(),
    outline = scheme.outlineVariant.rgb(),
    accent = scheme.primary.rgb(),
    onAccent = scheme.onPrimary.rgb(),
    container = scheme.primaryContainer.rgb(),
    onContainer = scheme.onPrimaryContainer.rgb(),
    gold = gold.rgb(),
    error = scheme.error.rgb(),
)

/** The colours drawn right now: a new theme, or light / dark, recolours an open page. */
@Composable
internal fun currentPageColors(darkTheme: Boolean): PageColors =
    pageColors(MaterialTheme.colorScheme, creditGold, darkTheme)

private fun Color.rgb(): Int = toArgb() and 0xFFFFFF
