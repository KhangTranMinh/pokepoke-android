package com.khangtm.pokepoke.business.pokemon.impl.data.local

import com.khangtm.pokepoke.business.pokemon.impl.data.remote.PokemonDetailDto
import com.khangtm.pokepoke.business.pokemon.impl.data.remote.PokemonListDto
import com.khangtm.pokepoke.business.pokemon.impl.data.remote.PokemonSearchDto
import kotlinx.serialization.json.Json

/**
 * Real responses of the backend dev instance (`curl https://dev.pokepoke-khang.duckdns.org/v1/pokemon...`: list,
 * detail 1 / 25 / 133, search `pikahcu`), unedited, in `src/test/resources`.
 */
internal object PokemonJsonSamples {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }

    fun text(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)) { "Missing test resource $name" }.readText()

    fun detail(name: String): PokemonDetailDto = json.decodeFromString(text(name))

    fun list(name: String): PokemonListDto = json.decodeFromString(text(name))

    fun search(name: String): PokemonSearchDto = json.decodeFromString(text(name))
}
