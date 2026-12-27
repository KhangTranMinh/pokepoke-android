package com.khangtm.pokepoke.feature.inapp.impl.presentation

import androidx.compose.runtime.Composable
import com.khangtm.pokepoke.feature.main.api.ShellCover

internal object InAppShellCover : ShellCover {
    @Composable
    override fun Content() = InAppRoute()
}
