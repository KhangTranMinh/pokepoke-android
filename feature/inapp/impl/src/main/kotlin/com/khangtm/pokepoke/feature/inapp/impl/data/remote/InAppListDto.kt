package com.khangtm.pokepoke.feature.inapp.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class InAppListDto(val items: List<InAppMessageDto> = emptyList())
