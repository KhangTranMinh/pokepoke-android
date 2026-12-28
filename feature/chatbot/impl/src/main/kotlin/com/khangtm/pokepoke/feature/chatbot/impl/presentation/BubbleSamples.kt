package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import com.khangtm.pokepoke.business.pokemon.api.EvolutionCondition
import com.khangtm.pokepoke.business.pokemon.api.EvolutionStage
import com.khangtm.pokepoke.business.pokemon.api.EvolutionTrigger
import com.khangtm.pokepoke.business.pokemon.api.PokemonStat
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.api.PokemonType
import com.khangtm.pokepoke.business.pokemon.api.StatType
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotCompareSide
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotPokemon

/** One sample of each bubble, for the previews and the screenshot tests. */
internal object BubbleSamples {
    private fun summary(id: Int, name: String) = PokemonSummary(id, name, "", "")

    private val pikachu = ChatbotPokemon(summary(25, "pikachu"), listOf(PokemonType.ELECTRIC))
    private val raichu = ChatbotPokemon(summary(26, "raichu"), listOf(PokemonType.ELECTRIC))

    /** Long names and two types: what breaks a narrow layout first. */
    private val crabominable = ChatbotPokemon(
        summary(740, "crabominable"),
        listOf(PokemonType.FIGHTING, PokemonType.ICE),
    )
    private val fletchinder = ChatbotPokemon(
        summary(662, "fletchinder"),
        listOf(PokemonType.FIRE, PokemonType.FLYING),
    )

    private fun stats(vararg values: Int) = StatType.entries.filter { it != StatType.UNKNOWN }
        .zip(values.toList()) { type, value -> PokemonStat(type, value) }

    private fun side(pokemon: ChatbotPokemon, height: Int, weight: Int, vararg values: Int) =
        ChatbotCompareSide(pokemon, stats(*values), values.sum(), height, weight)

    val image = ChatbotBubble.Image(25, "", "Pikachu")
    val card = ChatbotBubble.PokemonCard(pikachu)
    val longCard = ChatbotBubble.PokemonCard(crabominable)
    val list = ChatbotBubble.PokemonList(listOf(pikachu, crabominable, fletchinder, raichu))
    val stats = ChatbotBubble.Stats(pikachu, stats(35, 55, 40, 50, 50, 90), 320)
    val compare = ChatbotBubble.Compare(
        side(pikachu, 4, 60, 35, 55, 40, 50, 50, 90),
        side(raichu, 8, 300, 60, 90, 55, 90, 80, 110),
    )
    val longCompare = ChatbotBubble.Compare(
        side(crabominable, 17, 1800, 97, 132, 77, 62, 67, 43),
        side(fletchinder, 7, 160, 62, 73, 55, 56, 52, 84),
    )

    private fun stage(id: Int, name: String, condition: EvolutionCondition?, vararg next: EvolutionStage) =
        EvolutionStage(summary(id, name), condition, next.toList())

    val evolution = ChatbotBubble.EvolutionChain(
        stage(
            172, "pichu", null,
            stage(
                25, "pikachu", EvolutionCondition(EvolutionTrigger.LEVEL_UP, 10, null),
                stage(26, "raichu", EvolutionCondition(EvolutionTrigger.USE_ITEM, null, "thunder-stone")),
            ),
        ),
    )
}
