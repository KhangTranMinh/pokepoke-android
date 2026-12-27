package com.khangtm.pokepoke.feature.chatbot.impl.domain.model

import com.khangtm.pokepoke.business.pokemon.api.PokemonStat

/** One side of a comparison. */
internal data class ChatbotCompareSide(
    val pokemon: ChatbotPokemon,
    val stats: List<PokemonStat>,
    val total: Int,
    val heightDecimeters: Int,
    val weightHectograms: Int,
)
