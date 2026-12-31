package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTypeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What is passed to the pages, for every theme, light and dark (cross-platform docs). */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PageColorsTest {

    private val themeIds = listOf<String?>(null) + PokeTypeTheme.entries.map { it.id }

    private fun colors(): Map<Pair<String?, Boolean>, PageColors> {
        val all = mutableMapOf<Pair<String?, Boolean>, PageColors>()
        runComposeUiTest {
            setContent {
                for (id in themeIds) {
                    for (dark in listOf(false, true)) {
                        PokeTheme(darkTheme = dark, themeId = id) { all[id to dark] = currentPageColors(dark) }
                    }
                }
            }
            waitForIdle()
        }
        return all
    }

    private fun contrast(a: Int, b: Int): Float {
        val (low, high) = listOf(a, b).map { Color(0xFF000000.toInt() or it).luminance() }.sorted()
        return (high + 0.05f) / (low + 0.05f)
    }

    private fun PageColors.pairs(): List<Triple<String, Float, Float>> = listOf(
        "background" to background,
        "surface" to surface,
        "inset" to inset,
    ).flatMap { (name, under) ->
        listOf(
            Triple("text on $name", contrast(text, under), 4.5f),
            Triple("muted on $name", contrast(muted, under), 4.5f),
        )
    } + listOf("background" to background, "surface" to surface).flatMap { (name, under) ->
        listOf(
            Triple("accent on $name", contrast(accent, under), 4.5f),
            Triple("error on $name", contrast(error, under), 4.5f),
            Triple("gold on $name", contrast(gold, under), 3f),
        )
    } + listOf(
        Triple("onAccent on accent", contrast(onAccent, accent), 4.5f),
        Triple("onContainer on container", contrast(onContainer, container), 4.5f),
    )

    @Test
    fun `every pair the pages draw reads, in every theme`() {
        val all = colors()
        for (id in themeIds) {
            for (dark in listOf(false, true)) {
                val weakest = all.getValue(id to dark).pairs().filter { it.third == 4.5f }.minBy { it.second }
                println("contrast $id dark=$dark: ${weakest.first} ${weakest.second}")
            }
        }
        val failures = all.flatMap { (key, colors) ->
            colors.pairs().filter { it.second < it.third }.map { "$key ${it.first}: ${it.second}" }
        }

        assertEquals(themeIds.size * 2, all.size)
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `the default and Fire clearly differ`() {
        val all = colors()
        for (dark in listOf(false, true)) {
            val default = all.getValue(null to dark)
            val fire = all.getValue("fire" to dark)
            assertNotEquals(default.accent, fire.accent)
            assertNotEquals(default.container, fire.container)
            // Degrees apart on the colour wheel: a red and an orange.
            val apart = (hue(fire.accent) - hue(default.accent) + 360) % 360
            assertTrue("$apart", minOf(apart, 360 - apart) >= MIN_HUE_APART)
        }
    }

    /** The values the cross-platform sample app uses for the main app's default light scheme. */
    @Test
    fun `each role comes from the scheme`() {
        val default = colors().getValue(null to false)

        assertEquals(
            PageColors(
                background = 0xFEF8F8, surface = 0xFFFFFF, inset = 0xFCEDED, text = 0x2F1F23, muted = 0x5E4548,
                outline = 0xF4C5C4, accent = 0xBE1E37, onAccent = 0xFFFFFF, container = 0xFFDADC,
                onContainer = 0x400010, gold = 0xA87200, error = 0xBA1A1A,
            ),
            default,
        )
    }

    private fun hue(rgb: Int): Float {
        val (r, g, b) = listOf(16, 8, 0).map { ((rgb shr it) and 0xFF) / 255f }
        val max = maxOf(r, g, b)
        val span = max - minOf(r, g, b)
        val sector = when (max) {
            r -> ((g - b) / span).mod(6f)
            g -> (b - r) / span + 2
            else -> (r - g) / span + 4
        }
        return sector * 60
    }

    private companion object {
        const val MIN_HUE_APART = 20f
    }
}
