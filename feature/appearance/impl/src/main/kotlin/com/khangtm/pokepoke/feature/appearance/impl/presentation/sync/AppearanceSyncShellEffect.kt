package com.khangtm.pokepoke.feature.appearance.impl.presentation.sync

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.khangtm.pokepoke.feature.main.api.ShellEffect

/** Draws nothing: tells [AppearanceSyncViewModel] each time the app comes to the front. */
internal object AppearanceSyncShellEffect : ShellEffect {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        val viewModel = hiltViewModel<AppearanceSyncViewModel>()
        LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onForeground() }
    }
}
