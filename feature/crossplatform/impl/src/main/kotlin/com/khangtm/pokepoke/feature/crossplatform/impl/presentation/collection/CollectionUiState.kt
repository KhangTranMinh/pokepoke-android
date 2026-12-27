package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

internal data class CollectionUiState(
    /** The effective theme of the user (api.md §20); null = default. */
    val themeId: String? = null,
)
