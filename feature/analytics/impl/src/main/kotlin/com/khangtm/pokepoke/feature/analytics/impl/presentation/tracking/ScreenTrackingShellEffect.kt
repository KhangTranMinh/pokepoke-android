package com.khangtm.pokepoke.feature.analytics.impl.presentation.tracking

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.khangtm.pokepoke.feature.main.api.ShellEffect

/** Only creates [ScreenTrackingViewModel]; it draws nothing. */
internal object ScreenTrackingShellEffect : ShellEffect {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        hiltViewModel<ScreenTrackingViewModel>()
    }
}
