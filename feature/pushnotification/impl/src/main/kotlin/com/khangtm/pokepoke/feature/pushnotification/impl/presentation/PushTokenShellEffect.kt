package com.khangtm.pokepoke.feature.pushnotification.impl.presentation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.khangtm.pokepoke.feature.main.api.ShellEffect

/** Draws nothing: tells [PushTokenViewModel] each time the app comes to the front. */
internal object PushTokenShellEffect : ShellEffect {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        val viewModel = hiltViewModel<PushTokenViewModel>()
        LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onForeground() }
    }
}
