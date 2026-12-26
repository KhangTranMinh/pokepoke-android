package com.khangtm.pokepoke.feature.chat.impl.presentation.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble

private val CardWidth = 220.dp
private val CardImage = 160.dp

@Composable
internal fun PokemonCardBubble(bubble: ChatBubble.PokemonCard, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    PokemonTile(bubble.pokemon, bubble.pokemon.summary.imageUrl, CardImage, onOpen, modifier.width(CardWidth))
}
