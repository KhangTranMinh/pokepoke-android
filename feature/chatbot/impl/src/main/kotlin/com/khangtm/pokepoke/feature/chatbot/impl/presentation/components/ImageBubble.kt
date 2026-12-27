package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.business.pokemon.api.PokemonFormat
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.component.image.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One large picture; tapping it opens the details of the Pokémon. */
@Composable
internal fun ImageBubble(bubble: ChatbotBubble.Image, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    val description = bubble.description.ifBlank {
        stringResource(R.string.chatbot_image, PokemonFormat.displayId(bubble.pokemonId))
    }
    PokeCard(onClick = { onOpen(bubble.pokemonId) }, modifier = modifier) {
        RemoteImage(
            url = bubble.imageUrl,
            contentDescription = description,
            modifier = Modifier.padding(PokeSpacing.sm).size(PokeSizes.detailImage),
        )
    }
}
