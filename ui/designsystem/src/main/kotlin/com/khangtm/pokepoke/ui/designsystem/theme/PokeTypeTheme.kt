package com.khangtm.pokepoke.ui.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * The themes by Pokémon type (backend `docs/api.md` §20), the accent colours of the iOS table. [id] is the server's
 * `themeId`; no theme, or an id not listed here, is the default look.
 */
enum class PokeTypeTheme(val id: String, internal val light: Accent, internal val dark: Accent) {
    FIRE("fire", lightAccent(0xFFB3421A, 0xFFFFE3D7, 0xFF3A1204), darkAccent(0xFFFF9B73, 0xFF5C2109, 0xFFFFE3D7)),
    WATER("water", lightAccent(0xFF0B6B9E, 0xFFD3ECFA, 0xFF001E30), darkAccent(0xFF6CC7F5, 0xFF003A59, 0xFFD3ECFA)),
    GRASS("grass", lightAccent(0xFF2E7031, 0xFFD6F0D6, 0xFF06210A), darkAccent(0xFF86D489, 0xFF17421A, 0xFFD6F0D6)),
    ELECTRIC("electric", lightAccent(0xFF7A5900, 0xFFFFEDB3, 0xFF251A00), darkAccent(0xFFF6C945, 0xFF473500, 0xFFFFEDB3)),
    PSYCHIC("psychic", lightAccent(0xFFA8326E, 0xFFFFE0ED, 0xFF3B0520), darkAccent(0xFFF590C1, 0xFF5E1A3D, 0xFFFFE0ED)),
    DRAGON("dragon", lightAccent(0xFF4B46A8, 0xFFE6E4FF, 0xFF100C4A), darkAccent(0xFFB0ABFF, 0xFF2C2870, 0xFFE6E4FF));

    internal data class Accent(
        val primary: Color,
        val onPrimary: Color,
        val container: Color,
        val onContainer: Color,
    )

    companion object {
        fun of(id: String?): PokeTypeTheme? = entries.firstOrNull { it.id == id }
    }
}

private fun lightAccent(primary: Long, container: Long, onContainer: Long) =
    PokeTypeTheme.Accent(Color(primary), Color(0xFFFFFFFF), Color(container), Color(onContainer))

private fun darkAccent(primary: Long, container: Long, onContainer: Long) =
    PokeTypeTheme.Accent(Color(primary), Color(0xFF101216), Color(container), Color(onContainer))
