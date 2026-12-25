package com.khangtm.pokepoke.business.domain.pokemon.model

data class PokemonDetail(
    val summary: PokemonSummary,
    val heightDecimeters: Int,
    val weightHectograms: Int,
    val baseExperience: Int?,
    /** In slot order. */
    val types: List<PokemonType>,
    /** In slot order. */
    val abilities: List<PokemonAbility>,
    val stats: List<PokemonStat>,
    /** Root of the evolution chain. */
    val evolutionChain: EvolutionStage,
)
