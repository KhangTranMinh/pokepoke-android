package com.khangtm.pokepoke.feature.chat.impl.presentation

import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionCondition
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionTrigger
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonStat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonType
import com.khangtm.pokepoke.business.domain.pokemon.model.StatType
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatCompareSide
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatPokemon

/** One sample of each bubble, for the previews and the screenshot tests. */
internal object BubbleSamples {
    private fun summary(id: Int, name: String) = PokemonSummary(id, name, "", "")

    private val pikachu = ChatPokemon(summary(25, "pikachu"), listOf(PokemonType.ELECTRIC))
    private val raichu = ChatPokemon(summary(26, "raichu"), listOf(PokemonType.ELECTRIC))

    /** Long names and two types: what breaks a narrow layout first. */
    private val crabominable = ChatPokemon(
        summary(740, "crabominable"),
        listOf(PokemonType.FIGHTING, PokemonType.ICE),
    )
    private val fletchinder = ChatPokemon(
        summary(662, "fletchinder"),
        listOf(PokemonType.FIRE, PokemonType.FLYING),
    )

    private fun stats(vararg values: Int) = StatType.entries.filter { it != StatType.UNKNOWN }
        .zip(values.toList()) { type, value -> PokemonStat(type, value) }

    private fun side(pokemon: ChatPokemon, height: Int, weight: Int, vararg values: Int) =
        ChatCompareSide(pokemon, stats(*values), values.sum(), height, weight)

    val image = ChatBubble.Image(25, "", "Pikachu")
    val card = ChatBubble.PokemonCard(pikachu)
    val longCard = ChatBubble.PokemonCard(crabominable)
    val list = ChatBubble.PokemonList(listOf(pikachu, crabominable, fletchinder, raichu))
    val stats = ChatBubble.Stats(pikachu, stats(35, 55, 40, 50, 50, 90), 320)
    val compare = ChatBubble.Compare(
        side(pikachu, 4, 60, 35, 55, 40, 50, 50, 90),
        side(raichu, 8, 300, 60, 90, 55, 90, 80, 110),
    )
    val longCompare = ChatBubble.Compare(
        side(crabominable, 17, 1800, 97, 132, 77, 62, 67, 43),
        side(fletchinder, 7, 160, 62, 73, 55, 56, 52, 84),
    )

    private fun stage(id: Int, name: String, condition: EvolutionCondition?, vararg next: EvolutionStage) =
        EvolutionStage(summary(id, name), condition, next.toList())

    val evolution = ChatBubble.EvolutionChain(
        stage(
            172, "pichu", null,
            stage(
                25, "pikachu", EvolutionCondition(EvolutionTrigger.LEVEL_UP, 10, null),
                stage(26, "raichu", EvolutionCondition(EvolutionTrigger.USE_ITEM, null, "thunder-stone")),
            ),
        ),
    )
}
