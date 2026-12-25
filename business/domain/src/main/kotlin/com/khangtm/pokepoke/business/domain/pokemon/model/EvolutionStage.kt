package com.khangtm.pokepoke.business.domain.pokemon.model

data class EvolutionStage(
    val pokemon: PokemonSummary,
    /** Null at the root. */
    val condition: EvolutionCondition?,
    val evolvesTo: List<EvolutionStage>,
)
