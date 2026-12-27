package com.khangtm.pokepoke.feature.inapp.impl.data.local

import kotlinx.serialization.Serializable

@Serializable
internal data class PendingInAppAction(val messageId: String, val action: String)
