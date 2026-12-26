package com.khangtm.pokepoke.feature.chat.impl.data.remote

import kotlinx.serialization.Serializable

/** The bubble types of backend `docs/api.md` §17.3; `type` and `fallbackText` are read by the mapper. */
@Serializable
internal data class TextBubbleDto(val text: String)

@Serializable
internal data class ImageBubbleDto(val pokemonId: Int, val imageUrl: String)

@Serializable
internal data class PokemonCardBubbleDto(val pokemon: ChatPokemonDto)

@Serializable
internal data class PokemonListBubbleDto(val items: List<ChatPokemonDto>)

@Serializable
internal data class StatsBubbleDto(val pokemon: ChatPokemonDto, val stats: List<ChatStatDto>, val total: Int)

@Serializable
internal data class EvolutionChainBubbleDto(val chain: ChatEvolutionNodeDto)

@Serializable
internal data class CompareBubbleDto(val left: ChatCompareSideDto, val right: ChatCompareSideDto)
