package com.khangtm.pokepoke.feature.chatbot.impl.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class ChatbotMessageBody(val messageId: String, val text: String, val context: String)

/** Bubbles stay raw: each one is decoded on its own, so a bad one does not take the answer with it. */
@Serializable
internal data class ChatbotIntroDto(
    val bubbles: List<JsonElement>,
    val suggestions: List<String>,
    val creditCost: Int,
    val creditBalance: Int,
)

/** `intent` is for statistics only and `creditCost` of one answer is not shown: neither is read. */
@Serializable
internal data class ChatbotReplyDto(
    val bubbles: List<JsonElement>,
    val suggestions: List<String>,
    val actions: List<String>,
    val context: String,
    val creditBalance: Int,
)
