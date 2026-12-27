package com.khangtm.pokepoke.feature.main.api

import androidx.compose.runtime.Composable

/**
 * Something drawn over the whole app, the navigation bar included (docs/design/contracts.md §6): a feature contributes
 * one with Hilt `@IntoSet`. It is given the full size and draws nothing while it is not in use.
 */
interface ShellCover {
    @Composable
    fun Content()
}
