package com.khangtm.pokepoke.feature.chat.impl.data.remote

import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionCondition
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionTrigger
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonStat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonType
import com.khangtm.pokepoke.business.domain.pokemon.model.StatType
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatCompareSide
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatPokemon

/** Unknown PokeAPI keys map to UNKNOWN / OTHER, as in the detail of a Pokémon. */
internal fun ChatPokemonDto.toPokemon(): ChatPokemon = ChatPokemon(toSummary(), types.map(PokemonType::fromKey))

private fun ChatPokemonDto.toSummary(): PokemonSummary =
    PokemonSummary(id = id, name = name, imageUrl = imageUrl, thumbnailUrl = thumbnailUrl)

internal fun ChatStatDto.toStat(): PokemonStat = PokemonStat(StatType.fromKey(name), baseValue)

internal fun ChatEvolutionNodeDto.toStage(): EvolutionStage = EvolutionStage(
    pokemon = pokemon.toSummary(),
    condition = condition?.let { EvolutionCondition(EvolutionTrigger.fromKey(it.trigger), it.minLevel, it.item) },
    evolvesTo = evolvesTo.map { it.toStage() },
)

internal fun ChatCompareSideDto.toSide(): ChatCompareSide = ChatCompareSide(
    pokemon = pokemon.toPokemon(),
    stats = stats.map { it.toStat() },
    total = total,
    heightDecimeters = heightDecimeters,
    weightHectograms = weightHectograms,
)
