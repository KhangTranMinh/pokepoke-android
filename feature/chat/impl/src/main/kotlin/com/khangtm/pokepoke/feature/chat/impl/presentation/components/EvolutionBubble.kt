package com.khangtm.pokepoke.feature.chat.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionNode
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionStep
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionTree

/** The chain as Details draws it; no stage is marked as the current one. */
@Composable
internal fun EvolutionBubble(bubble: ChatBubble.EvolutionChain, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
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
