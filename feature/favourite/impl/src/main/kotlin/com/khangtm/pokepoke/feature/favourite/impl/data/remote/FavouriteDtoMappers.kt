package com.khangtm.pokepoke.feature.favourite.impl.data.remote

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.feature.favourite.impl.data.local.FavouriteEntity
import java.time.Instant

/** Throws `DateTimeParseException` for an `addedAt` that is not an ISO-8601 instant: call it inside `dataResultOf`. */
internal fun FavouriteItemDto.toEntity(): FavouriteEntity =
    FavouriteEntity(pokemonId = pokemon.id, addedAt = Instant.parse(addedAt).toEpochMilli())

internal fun FavouritePokemonDto.toSummary(): PokemonSummary =
    PokemonSummary(id = id, name = name, imageUrl = imageUrl, thumbnailUrl = thumbnailUrl)
