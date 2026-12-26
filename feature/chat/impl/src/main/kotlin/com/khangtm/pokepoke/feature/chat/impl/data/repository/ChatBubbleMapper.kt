package com.khangtm.pokepoke.feature.chat.impl.data.repository

import com.khangtm.pokepoke.feature.chat.impl.data.remote.TextBubbleDto
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement

private val json = Json { ignoreUnknownKeys = true }

/**
 * Never throws. An unknown `type`, a missing field or a wrong shape becomes [ChatBubble.Unknown] with the bubble's
 * `fallbackText`; null (nothing to show) when it has none. A new type is one more branch in [decode].
 */
internal fun JsonElement.toChatBubble(): ChatBubble? {
    val fields = this as? JsonObject ?: return null
    return decode(fields)
        ?: fields.string("fallbackText")?.takeIf { it.isNotBlank() }?.let { ChatBubble.Unknown(it) }
}

/** Null: a type this version does not know, or a bubble of a known type that does not decode. */
private fun decode(fields: JsonObject): ChatBubble? = try {
    when (fields.string("type")) {
        "text" -> ChatBubble.Text(json.decodeFromJsonElement<TextBubbleDto>(fields).text)
        else -> null
    }
} catch (e: IllegalArgumentException) {
    null // SerializationException is one.
}

private fun JsonObject.string(name: String): String? = (this[name] as? JsonPrimitive)?.takeIf { it.isString }?.content
