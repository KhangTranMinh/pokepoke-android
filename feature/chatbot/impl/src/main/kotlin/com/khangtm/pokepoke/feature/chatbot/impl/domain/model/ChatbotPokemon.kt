package com.khangtm.pokepoke.feature.chatbot.impl.domain.model

import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.api.PokemonType

/** A Pokémon as a bubble shows it: the summary of the app, with its types in slot order. */
internal data class ChatbotPokemon(val summary: PokemonSummary, val types: List<PokemonType>)
