package com.khangtm.pokepoke.feature.favourite.impl.domain.model

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary

internal data class FavouritePokemon(val pokemon: PokemonSummary, val addedAtEpochMillis: Long)
