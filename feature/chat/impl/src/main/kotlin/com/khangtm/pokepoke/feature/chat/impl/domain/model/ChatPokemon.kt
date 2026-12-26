package com.khangtm.pokepoke.feature.chat.impl.domain.model

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonType

/** A Pokémon as a bubble shows it: the summary of the app, with its types in slot order. */
internal data class ChatPokemon(val summary: PokemonSummary, val types: List<PokemonType>)
