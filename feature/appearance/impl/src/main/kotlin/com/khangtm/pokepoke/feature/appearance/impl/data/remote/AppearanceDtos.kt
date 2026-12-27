package com.khangtm.pokepoke.feature.appearance.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class AppearanceDto(
    val selected: SelectionDto,
    val effective: SelectionDto,
    val avatarImageUrl: String? = null,
    val options: OptionsDto = OptionsDto(),
)

@Serializable
internal data class SelectionDto(
    val avatarPokemonId: Int? = null,
    val frameId: String? = null,
    val themeId: String? = null,
    val iconId: String? = null,
)

@Serializable
internal data class OptionsDto(
    val frames: List<OptionDto> = emptyList(),
    val themes: List<OptionDto> = emptyList(),
)

@Serializable
internal data class OptionDto(val id: String, val requiredPlan: String? = null)
