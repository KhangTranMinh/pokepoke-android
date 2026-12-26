package com.khangtm.pokepoke.feature.chat.impl.data.remote

import kotlinx.serialization.Serializable

/** The Pokémon parts of the bubbles: `PokemonItem` and the shapes of the detail endpoint (api.md §3.1, §3.2). */
@Serializable
internal data class ChatPokemonDto(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val thumbnailUrl: String,
    val types: List<String>,
)

@Serializable
internal data class ChatStatDto(val name: String, val baseValue: Int)

@Serializable
internal data class ChatEvolutionNodeDto(
    val pokemon: ChatPokemonDto,
    val condition: ChatEvolutionConditionDto? = null,
    val evolvesTo: List<ChatEvolutionNodeDto>,
)

@Serializable
internal data class ChatEvolutionConditionDto(val trigger: String, val minLevel: Int? = null, val item: String? = null)

@Serializable
internal data class ChatCompareSideDto(
    val pokemon: ChatPokemonDto,
    val stats: List<ChatStatDto>,
    val total: Int,
    val heightDecimeters: Int,
    val weightHectograms: Int,
)
