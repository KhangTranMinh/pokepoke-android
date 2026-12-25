package com.khangtm.pokepoke.business.data.favourite.local

import com.khangtm.pokepoke.business.data.favourite.local.FavouriteEntity
import com.khangtm.pokepoke.business.domain.favourite.model.FavouriteEntry

internal fun FavouriteEntity.toModel(): FavouriteEntry = FavouriteEntry(pokemonId, addedAt)
