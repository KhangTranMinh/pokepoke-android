package com.khangtm.pokepoke.feature.inapp.impl.data.local

import kotlinx.serialization.Serializable

/** What is kept per user: the messages already shown, and what still has to be sent. */
@Serializable
internal data class InAppHistory(
    val shownIds: List<String> = emptyList(),
    val outbox: List<PendingInAppAction> = emptyList(),
)
