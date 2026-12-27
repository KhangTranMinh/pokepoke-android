package com.khangtm.pokepoke.feature.inappmessage.impl.data.local

import kotlinx.serialization.Serializable

@Serializable
internal data class PendingInAppMessageAction(val messageId: String, val action: String)
