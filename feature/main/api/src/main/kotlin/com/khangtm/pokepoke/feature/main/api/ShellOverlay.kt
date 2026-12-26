package com.khangtm.pokepoke.feature.main.api

import androidx.compose.runtime.Composable

/**
 * Something floating over the app's screens (docs/design/contracts.md §6): a feature contributes one with Hilt
 * `@IntoSet`; `MainShell` draws it in the bottom end corner of the content, above the navigation bar or beside the rail.
 * The height it takes there reaches the lists as `LocalShellOverlayPadding`, so it should keep that height while it is
 * only hidden for a moment, and draw nothing at all while it is not in use.
 */
interface ShellOverlay {
    /** [isNavigationBarVisible] as for [ShellEffect]. */
    @Composable
    fun Content(isNavigationBarVisible: Boolean)
}
