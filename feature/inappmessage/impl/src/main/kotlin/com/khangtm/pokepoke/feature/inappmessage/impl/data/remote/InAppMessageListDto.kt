package com.khangtm.pokepoke.feature.inappmessage.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class InAppMessageListDto(val items: List<InAppMessageDto> = emptyList())
