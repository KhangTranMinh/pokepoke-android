package com.khangtm.pokepoke.business.domain.pokemon.model

/**
 * [thumbnailUrl] is for the list / grid / favourite / evolution chain, [imageUrl] (full artwork) for the Details
 * header. Both are absolute URLs given by the backend.
 */
data class PokemonSummary(val id: Int, val name: String, val imageUrl: String, val thumbnailUrl: String)
