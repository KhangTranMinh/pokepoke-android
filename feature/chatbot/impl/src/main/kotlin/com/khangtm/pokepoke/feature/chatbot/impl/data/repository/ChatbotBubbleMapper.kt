package com.khangtm.pokepoke.feature.chatbot.impl.data.repository

import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.CompareBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.EvolutionChainBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.ImageBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.PokemonCardBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.PokemonListBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.StatsBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.TextBubbleDto
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.toPokemon
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.toSide
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.toStage
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.toStat
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement

private val json = Json { ignoreUnknownKeys = true }

/**
 * Never throws. An unknown `type`, a missing field or a wrong shape becomes [ChatbotBubble.Unknown] with the bubble's
 * `fallbackText`; null (nothing to show) when it has none. A new type is one more branch in [decode].
 */
internal fun JsonElement.toChatbotBubble(): ChatbotBubble? {
    val fields = this as? JsonObject ?: return null
    return decode(fields)
        ?: fields.string("fallbackText")?.takeIf { it.isNotBlank() }?.let { ChatbotBubble.Unknown(it) }
}

/** Null: a type this version does not know, or a bubble of a known type that does not decode or has nothing in it. */
private fun decode(fields: JsonObject): ChatbotBubble? = try {
    val description = fields.string("fallbackText").orEmpty()
    when (fields.string("type")) {
        "text" -> ChatbotBubble.Text(fields.to<TextBubbleDto>().text)
        "image" -> fields.to<ImageBubbleDto>().let { ChatbotBubble.Image(it.pokemonId, it.imageUrl, description) }
        "pokemon_card" -> ChatbotBubble.PokemonCard(fields.to<PokemonCardBubbleDto>().pokemon.toPokemon(), description)
        "pokemon_list" -> fields.to<PokemonListBubbleDto>().items.takeIf { it.isNotEmpty() }
            ?.let { items -> ChatbotBubble.PokemonList(items.map { it.toPokemon() }, description) }
        "stats" -> fields.to<StatsBubbleDto>().takeIf { it.stats.isNotEmpty() }
            ?.let { dto ->
                ChatbotBubble.Stats(dto.pokemon.toPokemon(), dto.stats.map { it.toStat() }, dto.total, description)
            }
        "evolution_chain" ->
            ChatbotBubble.EvolutionChain(fields.to<EvolutionChainBubbleDto>().chain.toStage(), description)
        "compare" -> fields.to<CompareBubbleDto>()
            .let { ChatbotBubble.Compare(it.left.toSide(), it.right.toSide(), description) }
        else -> null
    }
} catch (e: IllegalArgumentException) {
    null // SerializationException is one.
}

private inline fun <reified T> JsonObject.to(): T = json.decodeFromJsonElement<T>(this)

private fun JsonObject.string(name: String): String? = (this[name] as? JsonPrimitive)?.takeIf { it.isString }?.content
