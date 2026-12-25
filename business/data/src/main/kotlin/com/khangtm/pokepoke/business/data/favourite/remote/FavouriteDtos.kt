package com.khangtm.pokepoke.business.data.favourite.remote

import com.khangtm.pokepoke.business.data.pokemon.remote.PokemonItemDto
import kotlinx.serialization.Serializable

/** `GET v1/me/favourites`: newest first, no paging. */
@Serializable
internal data class FavouriteListDto(val items: List<FavouriteItemDto>)

/** [addedAt] is an ISO-8601 instant (`2026-12-01T08:00:00Z`). */
@Serializable
internal data class FavouriteItemDto(val pokemon: PokemonItemDto, val addedAt: String)
