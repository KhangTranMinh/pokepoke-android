package com.khangtm.pokepoke.feature.chatbot.impl.data.remote

import com.khangtm.pokepoke.business.pokemon.api.EvolutionCondition
import com.khangtm.pokepoke.business.pokemon.api.EvolutionStage
import com.khangtm.pokepoke.business.pokemon.api.EvolutionTrigger
import com.khangtm.pokepoke.business.pokemon.api.PokemonStat
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.api.PokemonType
import com.khangtm.pokepoke.business.pokemon.api.StatType
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotCompareSide
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotPokemon

/** Unknown PokeAPI keys map to UNKNOWN / OTHER, as in the detail of a Pokémon. */
internal fun ChatbotPokemonDto.toPokemon(): ChatbotPokemon = ChatbotPokemon(toSummary(), types.map(PokemonType::fromKey))

private fun ChatbotPokemonDto.toSummary(): PokemonSummary =
    PokemonSummary(id = id, name = name, imageUrl = imageUrl, thumbnailUrl = thumbnailUrl)

internal fun ChatbotStatDto.toStat(): PokemonStat = PokemonStat(StatType.fromKey(name), baseValue)

internal fun ChatbotEvolutionNodeDto.toStage(): EvolutionStage = EvolutionStage(
    pokemon = pokemon.toSummary(),
    condition = condition?.let { EvolutionCondition(EvolutionTrigger.fromKey(it.trigger), it.minLevel, it.item) },
    evolvesTo = evolvesTo.map { it.toStage() },
)

internal fun ChatbotCompareSideDto.toSide(): ChatbotCompareSide = ChatbotCompareSide(
    pokemon = pokemon.toPokemon(),
    stats = stats.map { it.toStat() },
    total = total,
    heightDecimeters = heightDecimeters,
    weightHectograms = weightHectograms,
)
