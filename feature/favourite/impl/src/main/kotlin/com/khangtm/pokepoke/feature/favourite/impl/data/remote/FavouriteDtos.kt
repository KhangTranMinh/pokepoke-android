package com.khangtm.pokepoke.feature.favourite.impl.data.remote

import kotlinx.serialization.Serializable

/** `GET v1/me/favourites`: newest first, no paging. */
@Serializable
internal data class FavouriteListDto(val items: List<FavouriteItemDto>)

/** [addedAt] is an ISO-8601 instant (`2026-12-01T08:00:00Z`). */
@Serializable
internal data class FavouriteItemDto(val pokemon: FavouritePokemonDto, val addedAt: String)

/** The backend's Pokémon item (backend `docs/api.md` §2); `types` is not read. */
@Serializable
internal data class FavouritePokemonDto(val id: Int, val name: String, val imageUrl: String, val thumbnailUrl: String)
