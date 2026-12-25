package com.khangtm.pokepoke.feature.favourite.impl.data.local

import com.khangtm.pokepoke.feature.favourite.impl.data.local.FavouriteEntity
import com.khangtm.pokepoke.feature.favourite.impl.domain.model.FavouriteEntry

internal fun FavouriteEntity.toModel(): FavouriteEntry = FavouriteEntry(pokemonId, addedAt)
