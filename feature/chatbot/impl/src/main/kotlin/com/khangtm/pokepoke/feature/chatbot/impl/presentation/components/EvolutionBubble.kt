package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.business.pokemon.api.EvolutionStage
import com.khangtm.pokepoke.business.pokemon.api.PokemonFormat
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionNode
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionStep
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionTree

/** The chain as Details draws it; no stage is marked as the current one. */
@Composable
internal fun EvolutionBubble(bubble: ChatbotBubble.EvolutionChain, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    EvolutionTree(root = bubble.root.toNode(), currentId = null, onOpen = onOpen, modifier = modifier)
}

private fun EvolutionStage.toNode(): EvolutionNode = EvolutionNode(
    id = pokemon.id,
    number = PokemonFormat.displayId(pokemon.id),
    name = PokemonFormat.displayName(pokemon.name),
    imageUrl = pokemon.thumbnailUrl,
    step = condition?.let {
        EvolutionStep(it.trigger.key, it.minLevel, it.item?.let(PokemonFormat::displayName))
    },
    evolvesTo = evolvesTo.map { it.toNode() },
)
