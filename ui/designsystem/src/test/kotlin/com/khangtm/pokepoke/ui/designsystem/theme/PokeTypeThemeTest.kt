package com.khangtm.pokepoke.ui.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PokeTypeThemeTest {

    private val themeIds = listOf<String?>(null) + PokeTypeTheme.entries.map { it.id }

    private fun contrast(a: Color, b: Color): Float {
        val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
        return (high + 0.05f) / (low + 0.05f)
    }

    private fun ColorScheme.surfaces() = listOf(
        "background" to background,
        "surface" to surface,
        "surfaceContainerLowest" to surfaceContainerLowest,
        "surfaceContainerLow" to surfaceContainerLow,
        "surfaceContainer" to surfaceContainer,
        "surfaceContainerHigh" to surfaceContainerHigh,
        "surfaceContainerHighest" to surfaceContainerHighest,
    )

    /** Text colour on its background, with the names for the failure message. */
    private fun ColorScheme.textPairs(): List<Triple<String, Color, Color>> = listOf(
        Triple("onPrimary", onPrimary, primary),
        Triple("onPrimaryContainer", onPrimaryContainer, primaryContainer),
        // The "not updated" line of the balance card.
        Triple("error on primaryContainer", error, primaryContainer),
        Triple("onSecondary", onSecondary, secondary),
        Triple("onSecondaryContainer", onSecondaryContainer, secondaryContainer),
        Triple("onTertiary", onTertiary, tertiary),
        Triple("onTertiaryContainer", onTertiaryContainer, tertiaryContainer),
        Triple("onError", onError, error),
        Triple("onErrorContainer", onErrorContainer, errorContainer),
        Triple("onBackground", onBackground, background),
        Triple("onSurfaceVariant on surfaceVariant", onSurfaceVariant, surfaceVariant),
        Triple("inverseOnSurface", inverseOnSurface, inverseSurface),
        Triple("inversePrimary", inversePrimary, inverseSurface),
    ) + surfaces().flatMap { (name, surfaceColor) ->
        listOf(
            Triple("onSurface on $name", onSurface, surfaceColor),
            Triple("onSurfaceVariant on $name", onSurfaceVariant, surfaceColor),
            Triple("error on $name", error, surfaceColor),
        )
    } + surfaces().filter { it.first != "surfaceContainerHighest" }.map { (name, surfaceColor) ->
        // Primary as text: screens, cards (Low), sheets and dialogs (High). Nothing of the app writes it on Highest.
        Triple("primary on $name", primary, surfaceColor)
    }

    @Test
    fun `every text colour of every theme reads on its background`() {
        val failures = themeIds.flatMap { id ->
            listOf(false, true).flatMap { dark ->
                pokeColorScheme(id, dark).textPairs()
                    // The default scheme keeps the Material inverse colours it had before the themes.
                    .filter { id != null || it.first != "inversePrimary" }
                    .filter { contrast(it.second, it.third) < MIN_CONTRAST }
                    .map { "$id dark=$dark ${it.first}: ${contrast(it.second, it.third)}" }
            }
        }

        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `the credit gold shows on every surface of every theme`() {
        val failures = themeIds.flatMap { id ->
            listOf(false, true).flatMap { dark ->
                val scheme = pokeColorScheme(id, dark)
                val gold = if (dark) DarkCreditGold else LightCreditGold
                (scheme.surfaces() + ("primaryContainer" to scheme.primaryContainer))
                    .filter { contrast(gold, it.second) < MIN_GRAPHIC_CONTRAST }
                    .map { "$id dark=$dark gold on ${it.first}: ${contrast(gold, it.second)}" }
            }
        }

        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `the green of gained credit reads on every surface of every theme`() {
        val failures = themeIds.flatMap { id ->
            listOf(false, true).flatMap { dark ->
                val gain = if (dark) DarkCreditGain else LightCreditGain
                pokeColorScheme(id, dark).surfaces()
                    .filter { contrast(gain, it.second) < MIN_CONTRAST }
                    .map { "$id dark=$dark gain on ${it.first}: ${contrast(gain, it.second)}" }
            }
        }

        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `no theme and an unknown one are the default scheme itself`() {
        for (id in listOf(null, "shadow")) {
            assertSame(PokeLightColorScheme, pokeColorScheme(id, darkTheme = false))
            assertSame(PokeDarkColorScheme, pokeColorScheme(id, darkTheme = true))
        }
    }

    @Test
    fun `the accents are those of the table`() {
        assertEquals(Color(0xFF0B6B9E), pokeColorScheme("water", darkTheme = false).primary)
        assertEquals(Color(0xFF6CC7F5), pokeColorScheme("water", darkTheme = true).primary)
        assertEquals(Color(0xFF5C2109), pokeColorScheme("fire", darkTheme = true).primaryContainer)
        assertEquals(Color(0xFFE6E4FF), pokeColorScheme("dragon", darkTheme = false).primaryContainer)
        assertEquals(6, PokeTypeTheme.entries.size)
    }

    @Test
    fun `a new themeId recolours at once, nested themes included`() = runComposeUiTest {
        var themeId by mutableStateOf<String?>(null)
        var primary: Color? = null
        setContent {
            PokeTheme(darkTheme = false, themeId = themeId) {
                PokeTheme(darkTheme = false) { primary = MaterialTheme.colorScheme.primary }
            }
        }
        waitForIdle()
        assertEquals(PokeLightColorScheme.primary, primary)

        themeId = "grass"
        waitForIdle()
        assertEquals(Color(0xFF2E7031), primary)

        themeId = null
        waitForIdle()
        assertEquals(PokeLightColorScheme.primary, primary)
    }

    private companion object {
        const val MIN_CONTRAST = 4.5f

        /** For icons and other graphics (WCAG 1.4.11). */
        const val MIN_GRAPHIC_CONTRAST = 3f
    }
}
