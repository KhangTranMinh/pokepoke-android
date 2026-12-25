package com.khangtm.pokepoke.business.domain.favourite.model

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary

data class FavouritePokemon(val pokemon: PokemonSummary, val addedAtEpochMillis: Long)
