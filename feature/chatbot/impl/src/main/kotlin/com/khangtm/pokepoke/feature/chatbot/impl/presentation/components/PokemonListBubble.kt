package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

private val ItemWidth = 144.dp

/**
 * A horizontal list. All of its (at most 10) items are composed, so its height does not change while it is scrolled.
 */
@Composable
internal fun PokemonListBubble(bubble: ChatbotBubble.PokemonList, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
    ) {
        bubble.items.forEach { pokemon ->
            PokemonTile(
                pokemon = pokemon,
                imageUrl = pokemon.summary.thumbnailUrl,
                imageSize = PokeSizes.cardImage,
                onOpen = onOpen,
                modifier = Modifier.width(ItemWidth),
            )
        }
    }
}
