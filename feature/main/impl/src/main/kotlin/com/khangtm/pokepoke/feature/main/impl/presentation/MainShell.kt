package com.khangtm.pokepoke.feature.main.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import com.khangtm.pokepoke.feature.main.api.ShellCover
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.feature.main.api.ShellOverlay
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * App shell (docs/design/screens.md §1.2): a bottom bar on phones, a navigation rail on wide windows
 * (`NavigationSuiteScaffold` picks by window size), around [content] (the `NavDisplay`).
 *
 * - Only destinations whose [TopLevelDestination.isVisible] is true are shown; no tab is drawn before all have answered,
 *   so tabs never shift at start. Standing on the root of a hidden one goes to the first visible one.
 * - The selected tab is the destination whose key is the first key of the back stack.
 * - Clicking a tab resets the stack to that tab's root (also when it is already selected).
 * - The bar is hidden while the top key is [FullScreen], or when the root key is no destination (e.g. onboarding).
 * - Every [ShellEffect] is composed once, told whether the bar is visible.
 * - Every [ShellOverlay] is drawn in the bottom end corner of [content]; the height they take there is given to
 *   [content] as [LocalShellOverlayPadding].
 * - Every [ShellCover] is drawn over the whole shell, the navigation bar included.
 */
@Composable
fun MainShell(
    navigator: Navigator,
    destinations: Set<TopLevelDestination>,
    effects: Set<ShellEffect> = emptySet(),
    modifier: Modifier = Modifier,
    overlays: Set<ShellOverlay> = emptySet(),
    covers: Set<ShellCover> = emptySet(),
    content: @Composable () -> Unit,
) {
    val sorted = remember(destinations) { destinations.sortedBy { it.order } }
    val visibility = remember(sorted) { visibleDestinations(sorted) }
    // Null until every destination has answered.
    val visible by visibility.collectAsState(initial = null)
    val backStack = navigator.backStack
    val selected = sorted.firstOrNull { it.key == backStack.firstOrNull() }
    val showNavigation = selected != null && backStack.lastOrNull() !is FullScreen
    val navigationType = if (showNavigation) {
        NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    } else {
        NavigationSuiteType.None
    }

    // Only when standing on it: a screen above the hidden tab stays until the user goes back.
    val isOnHiddenTab = selected != null && backStack.size == 1 && visible?.contains(selected) == false
    LaunchedEffect(isOnHiddenTab) {
        val fallback = if (isOnHiddenTab) sorted.firstOrNull { visible?.contains(it) == true } else null
        if (fallback != null) navigator.execute(NavRequest.ResetTo(listOf(fallback.key)))
    }

    effects.forEach { effect -> key(effect) { effect.Content(isNavigationBarVisible = showNavigation) } }

    NavigationSuiteScaffold(
        navigationItems = {
            sorted.filter { visible?.contains(it) == true }.forEach { destination ->
                val isSelected = destination == selected
                NavigationSuiteItem(
                    selected = isSelected,
                    onClick = { navigator.execute(NavRequest.ResetTo(listOf(destination.key))) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) destination.selectedIcon else destination.icon,
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(destination.label)) },
                    navigationSuiteType = navigationType,
                )
            }
        },
        modifier = modifier,
        navigationSuiteType = navigationType,
        content = { ContentWithOverlays(overlays, showNavigation, content) },
    )

    // After the scaffold, so they are above it.
    covers.forEach { cover -> key(cover) { cover.Content() } }
}

/** The overlays are above [content] and clear of the system bars the shell has not taken. */
@Composable
private fun ContentWithOverlays(
    overlays: Set<ShellOverlay>,
    isNavigationBarVisible: Boolean,
    content: @Composable () -> Unit,
) {
    var overlayHeight by remember { mutableIntStateOf(0) }
    val padding = with(LocalDensity.current) { overlayHeight.toDp() }
    Box(propagateMinConstraints = true) {
        CompositionLocalProvider(LocalShellOverlayPadding provides padding, content = content)
        if (overlays.isNotEmpty()) {
            Box(
                Modifier
                    .matchParentSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Bottom)),
                contentAlignment = Alignment.BottomEnd,
            ) {
                Column(Modifier.onSizeChanged { overlayHeight = it.height }, horizontalAlignment = Alignment.End) {
                    overlays.forEach { overlay -> key(overlay) { overlay.Content(isNavigationBarVisible) } }
                }
            }
        }
    }
}

private fun visibleDestinations(destinations: List<TopLevelDestination>): Flow<Set<TopLevelDestination>> =
    if (destinations.isEmpty()) {
        flowOf(emptySet())
    } else {
        combine(destinations.map { destination -> destination.isVisible.map { destination to it } }) { answers ->
            answers.filter { it.second }.map { it.first }.toSet()
        }
    }
