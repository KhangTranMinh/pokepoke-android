package com.khangtm.pokepoke.feature.inappmessage.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class InAppMessageDto(
    val id: String? = null,
    val template: String? = null,
    val title: String? = null,
    val body: String? = null,
    val imageUrl: String? = null,
    val buttonText: String? = null,
    val link: String? = null,
    val expiresAt: String? = null,
)
