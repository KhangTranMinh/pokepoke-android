package com.khangtm.pokepoke.feature.chat.impl.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.ui.common.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.PokeCard
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One large picture; tapping it opens the details of the Pokémon. */
@Composable
internal fun ImageBubble(bubble: ChatBubble.Image, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    val description = bubble.description.ifBlank {
        stringResource(R.string.chat_image, PokemonFormat.displayId(bubble.pokemonId))
    }
    PokeCard(onClick = { onOpen(bubble.pokemonId) }, modifier = modifier) {
        RemoteImage(
            url = bubble.imageUrl,
            contentDescription = description,
            modifier = Modifier.padding(PokeSpacing.sm).size(PokeSizes.detailImage),
        )
    }
}
