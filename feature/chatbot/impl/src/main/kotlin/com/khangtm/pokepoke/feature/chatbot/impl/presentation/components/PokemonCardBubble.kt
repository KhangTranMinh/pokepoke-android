package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble

private val CardWidth = 220.dp
private val CardImage = 160.dp

@Composable
internal fun PokemonCardBubble(bubble: ChatbotBubble.PokemonCard, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    PokemonTile(bubble.pokemon, bubble.pokemon.summary.imageUrl, CardImage, onOpen, modifier.width(CardWidth))
}
