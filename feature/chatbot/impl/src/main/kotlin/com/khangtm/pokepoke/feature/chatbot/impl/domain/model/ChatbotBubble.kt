package com.khangtm.pokepoke.feature.chatbot.impl.domain.model

import com.khangtm.pokepoke.business.pokemon.api.EvolutionStage
import com.khangtm.pokepoke.business.pokemon.api.PokemonStat

/**
 * One piece of an answer (backend `docs/api.md` §17.3). Each carries all it needs to be drawn. [description] is the
 * text the server sends with every type but `text` (`fallbackText`): read out by TalkBack, empty when missing.
 */
internal sealed interface ChatbotBubble {
    val description: String

    data class Text(val text: String) : ChatbotBubble {
        override val description: String get() = text
    }

    /** One large picture of the Pokémon [pokemonId]. */
    data class Image(val pokemonId: Int, val imageUrl: String, override val description: String = "") : ChatbotBubble

    data class PokemonCard(val pokemon: ChatbotPokemon, override val description: String = "") : ChatbotBubble

    /** Never empty. */
    data class PokemonList(val items: List<ChatbotPokemon>, override val description: String = "") : ChatbotBubble

    data class Stats(
        val pokemon: ChatbotPokemon,
        val stats: List<PokemonStat>,
        val total: Int,
        override val description: String = "",
    ) : ChatbotBubble

    data class EvolutionChain(val root: EvolutionStage, override val description: String = "") : ChatbotBubble

    /** Two Pokémon side by side; neither wins. */
    data class Compare(
        val left: ChatbotCompareSide,
        val right: ChatbotCompareSide,
        override val description: String = "",
    ) : ChatbotBubble

    /** A type this version cannot draw, or a bubble that did not decode: shown as the text the server sent for that. */
    data class Unknown(val fallbackText: String) : ChatbotBubble {
        override val description: String get() = fallbackText
    }
}
