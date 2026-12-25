package com.khangtm.pokepoke.business.data.pokemon.remote

import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionCondition
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionTrigger
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonAbility
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonStat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonType
import com.khangtm.pokepoke.business.domain.pokemon.model.StatType

internal fun PokemonItemDto.toSummary(): PokemonSummary =
    PokemonSummary(id = id, name = name, imageUrl = imageUrl, thumbnailUrl = thumbnailUrl)

/** `types` / `stats` / `abilities` / `condition.trigger` are PokeAPI keys: unknown keys map to UNKNOWN / OTHER. */
internal fun PokemonDetailDto.toDetail(): PokemonDetail = PokemonDetail(
    summary = PokemonSummary(id = id, name = name, imageUrl = imageUrl, thumbnailUrl = thumbnailUrl),
    heightDecimeters = heightDecimeters,
    weightHectograms = weightHectograms,
    baseExperience = baseExperience,
    types = types.map(PokemonType::fromKey),
    abilities = abilities.map { PokemonAbility(it.name, it.isHidden) },
    stats = stats.map { PokemonStat(StatType.fromKey(it.name), it.baseValue) },
    evolutionChain = evolutionChain.toStage(isRoot = true),
)

private fun EvolutionNodeDto.toStage(isRoot: Boolean): EvolutionStage = EvolutionStage(
    pokemon = pokemon.toSummary(),
    condition = if (isRoot) null else condition?.toCondition(),
    evolvesTo = evolvesTo.map { it.toStage(isRoot = false) },
)

private fun EvolutionConditionDto.toCondition(): EvolutionCondition = EvolutionCondition(
    trigger = EvolutionTrigger.fromKey(trigger),
    minLevel = minLevel,
    item = item,
)
