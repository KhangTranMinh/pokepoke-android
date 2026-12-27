package com.khangtm.pokepoke.feature.chatbot.impl.data.remote

import kotlinx.serialization.Serializable

/** The bubble types of backend `docs/api.md` §17.3; `type` and `fallbackText` are read by the mapper. */
@Serializable
internal data class TextBubbleDto(val text: String)

@Serializable
internal data class ImageBubbleDto(val pokemonId: Int, val imageUrl: String)

@Serializable
internal data class PokemonCardBubbleDto(val pokemon: ChatbotPokemonDto)

@Serializable
internal data class PokemonListBubbleDto(val items: List<ChatbotPokemonDto>)

@Serializable
internal data class StatsBubbleDto(val pokemon: ChatbotPokemonDto, val stats: List<ChatbotStatDto>, val total: Int)

@Serializable
internal data class EvolutionChainBubbleDto(val chain: ChatbotEvolutionNodeDto)

@Serializable
internal data class CompareBubbleDto(val left: ChatbotCompareSideDto, val right: ChatbotCompareSideDto)
