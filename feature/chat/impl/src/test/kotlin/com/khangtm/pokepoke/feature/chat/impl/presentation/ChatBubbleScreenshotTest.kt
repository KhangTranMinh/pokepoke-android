package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.feature.chat.impl.presentation.components.BotMessage
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A narrow phone and an unfolded foldable, tall enough for the whole of a comparison. */
private const val NARROW = "w320dp-h900dp-xhdpi"
private const val FOLDABLE = "w673dp-h900dp-xhdpi"

/** One answer of one bubble, as the list draws it. Images never load here: they show their placeholder. */
internal fun captureBubble(name: String, bubble: ChatBubble, reveal: Reveal? = null) =
    runComposeScreenshotLightDark(name) { dark ->
        PokeTheme(dark) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxWidth().padding(PokeSpacing.lg), contentAlignment = Alignment.TopCenter) {
                    BotMessage(
                        item = ChatItem.Bot(1, listOf(bubble), emptyList()),
                        actions = emptyList(),
                        isLatestAnswer = false,
                        reveal = reveal,
                        onAction = {},
                        modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth),
                    )
                }
            }
        }
    }

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = NARROW)
class ChatBubbleScreenshot1Test {
    @Test
    fun image() = captureBubble("chat_bubble_image", BubbleSamples.image)

    @Test
    fun card() = captureBubble("chat_bubble_pokemon_card", BubbleSamples.card)

    @Test
    fun list() = captureBubble("chat_bubble_pokemon_list", BubbleSamples.list)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = NARROW)
class ChatBubbleScreenshot2Test {
    @Test
    fun stats() = captureBubble("chat_bubble_stats", BubbleSamples.stats)

    @Test
    fun evolution() = captureBubble("chat_bubble_evolution_chain", BubbleSamples.evolution)

    @Test
    fun compare() = captureBubble("chat_bubble_compare", BubbleSamples.compare)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = FOLDABLE)
class ChatBubbleScreenshot3Test {
    @Test
    fun image() = captureBubble("chat_bubble_image_foldable", BubbleSamples.image)

    @Test
    fun card() = captureBubble("chat_bubble_pokemon_card_foldable", BubbleSamples.card)

    @Test
    fun list() = captureBubble("chat_bubble_pokemon_list_foldable", BubbleSamples.list)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = FOLDABLE)
class ChatBubbleScreenshot4Test {
    @Test
    fun stats() = captureBubble("chat_bubble_stats_foldable", BubbleSamples.stats)

    @Test
    fun evolution() = captureBubble("chat_bubble_evolution_chain_foldable", BubbleSamples.evolution)

    @Test
    fun compare() = captureBubble("chat_bubble_compare_foldable", BubbleSamples.compare)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-$NARROW")
class ChatBubbleScreenshot5Test {
    @Test
    fun longCompare() = captureBubble("chat_bubble_compare_vi_narrow", BubbleSamples.longCompare)

    @Test
    fun longCard() = captureBubble("chat_bubble_pokemon_card_vi_narrow", BubbleSamples.longCard)

    @Test
    fun evolution() = captureBubble("chat_bubble_evolution_chain_vi_narrow", BubbleSamples.evolution)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w320dp-h1400dp-xhdpi", fontScale = 2f)
class ChatBubbleScreenshot6Test {
    @Test
    fun longCompare() = captureBubble("chat_bubble_compare_large_text", BubbleSamples.longCompare)

    @Test
    fun stats() = captureBubble("chat_bubble_stats_large_text", BubbleSamples.stats)

    @Test
    fun evolution() = captureBubble("chat_bubble_evolution_chain_large_text", BubbleSamples.evolution)
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = NARROW)
class ChatBubbleScreenshot7Test {
    @Test
    fun typing() = captureBubble("chat_bubble_text_typing", ChatBubble.Text("Chuỗi tiến hóa của Pikachu gồm ba bậc."), Reveal(1, bubble = 0, letters = 14))
}
