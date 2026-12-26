package com.khangtm.pokepoke.feature.chat.impl.domain.model

import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonStat

/**
 * One piece of an answer (backend `docs/api.md` §17.3). Each carries all it needs to be drawn. [description] is the
 * text the server sends with every type but `text` (`fallbackText`): read out by TalkBack, empty when missing.
 */
internal sealed interface ChatBubble {
    val description: String

    data class Text(val text: String) : ChatBubble {
        override val description: String get() = text
    }

    /** One large picture of the Pokémon [pokemonId]. */
    data class Image(val pokemonId: Int, val imageUrl: String, override val description: String = "") : ChatBubble

    data class PokemonCard(val pokemon: ChatPokemon, override val description: String = "") : ChatBubble

    /** Never empty. */
    data class PokemonList(val items: List<ChatPokemon>, override val description: String = "") : ChatBubble

    data class Stats(
        val pokemon: ChatPokemon,
        val stats: List<PokemonStat>,
        val total: Int,
        override val description: String = "",
    ) : ChatBubble

    data class EvolutionChain(val root: EvolutionStage, override val description: String = "") : ChatBubble

    /** Two Pokémon side by side; neither wins. */
    data class Compare(
        val left: ChatCompareSide,
        val right: ChatCompareSide,
        override val description: String = "",
    ) : ChatBubble

    /** A type this version cannot draw, or a bubble that did not decode: shown as the text the server sent for that. */
    data class Unknown(val fallbackText: String) : ChatBubble {
        override val description: String get() = fallbackText
    }
}
