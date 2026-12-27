package com.khangtm.pokepoke.feature.inappmessage.impl.data.local

import kotlinx.serialization.Serializable

/** What is kept per user: the messages already shown, and what still has to be sent. */
@Serializable
internal data class InAppMessageHistory(
    val shownIds: List<String> = emptyList(),
    val outbox: List<PendingInAppMessageAction> = emptyList(),
)
