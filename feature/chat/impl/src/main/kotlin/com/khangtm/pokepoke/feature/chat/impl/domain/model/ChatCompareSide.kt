package com.khangtm.pokepoke.feature.chat.impl.domain.model

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonStat

/** One side of a comparison. */
internal data class ChatCompareSide(
    val pokemon: ChatPokemon,
    val stats: List<PokemonStat>,
    val total: Int,
    val heightDecimeters: Int,
    val weightHectograms: Int,
)
