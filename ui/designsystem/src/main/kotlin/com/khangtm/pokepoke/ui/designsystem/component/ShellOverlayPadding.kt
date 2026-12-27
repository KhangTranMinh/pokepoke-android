package com.khangtm.pokepoke.ui.designsystem.component

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Height the app shell's floating overlay takes at the bottom of the content (0 without one). The lists of the root tabs
 * add it below their last item, and their snackbars sit above it.
 */
val LocalShellOverlayPadding = compositionLocalOf { 0.dp }
