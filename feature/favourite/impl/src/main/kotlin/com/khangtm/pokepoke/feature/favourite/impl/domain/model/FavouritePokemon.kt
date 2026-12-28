package com.khangtm.pokepoke.feature.favourite.impl.domain.model

import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary

internal data class FavouritePokemon(val pokemon: PokemonSummary, val addedAtEpochMillis: Long)
