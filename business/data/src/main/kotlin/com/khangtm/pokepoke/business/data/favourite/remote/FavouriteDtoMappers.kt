package com.khangtm.pokepoke.business.data.favourite.remote

import com.khangtm.pokepoke.business.data.favourite.local.FavouriteEntity
import java.time.Instant

/** Throws `DateTimeParseException` for an `addedAt` that is not an ISO-8601 instant: call it inside `dataResultOf`. */
internal fun FavouriteItemDto.toEntity(): FavouriteEntity =
    FavouriteEntity(pokemonId = pokemon.id, addedAt = Instant.parse(addedAt).toEpochMilli())
