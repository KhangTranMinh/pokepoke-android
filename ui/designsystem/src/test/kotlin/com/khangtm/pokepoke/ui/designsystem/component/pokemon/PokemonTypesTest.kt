package com.khangtm.pokepoke.ui.designsystem.component.pokemon

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class PokemonTypesTest {

    @Test
    fun `a type has its brand color and readable text on it`() {
        assertEquals(Color(0xFFF7D02C), pokemonTypeColor("electric"))
        assertEquals(Color.Black, pokemonTypeColor("electric").contentColor())
        assertEquals(Color.White, pokemonTypeColor("dragon").contentColor())
        assertEquals(pokemonTypeColor("unknown"), pokemonTypeColor("shadow"))
    }
}
