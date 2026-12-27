package com.khangtm.pokepoke.feature.chatbot.impl.data.remote

import kotlinx.serialization.Serializable

/** The Pokémon parts of the bubbles: `PokemonItem` and the shapes of the detail endpoint (api.md §3.1, §3.2). */
@Serializable
internal data class ChatbotPokemonDto(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val thumbnailUrl: String,
    val types: List<String>,
)

@Serializable
internal data class ChatbotStatDto(val name: String, val baseValue: Int)

@Serializable
internal data class ChatbotEvolutionNodeDto(
    val pokemon: ChatbotPokemonDto,
    val condition: ChatbotEvolutionConditionDto? = null,
    val evolvesTo: List<ChatbotEvolutionNodeDto>,
)

@Serializable
internal data class ChatbotEvolutionConditionDto(val trigger: String, val minLevel: Int? = null, val item: String? = null)

@Serializable
internal data class ChatbotCompareSideDto(
    val pokemon: ChatbotPokemonDto,
    val stats: List<ChatbotStatDto>,
    val total: Int,
    val heightDecimeters: Int,
    val weightHectograms: Int,
)
