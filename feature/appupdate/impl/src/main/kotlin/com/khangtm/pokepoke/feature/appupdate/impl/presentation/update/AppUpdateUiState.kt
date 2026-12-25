package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

internal data class AppUpdateUiState(
    /** The blocking screen replaces the whole app. */
    val isRequired: Boolean = false,
    /** Newer version offered by the banner, null for no banner. */
    val availableVersion: String? = null,
    /** Store page; null hides the "Update" button. */
    val updateUrl: String? = null,
)
