package com.khangtm.pokepoke.business.pokemon.api

data class EvolutionStage(
    val pokemon: PokemonSummary,
    /** Null at the root. */
    val condition: EvolutionCondition?,
    val evolvesTo: List<EvolutionStage>,
)
