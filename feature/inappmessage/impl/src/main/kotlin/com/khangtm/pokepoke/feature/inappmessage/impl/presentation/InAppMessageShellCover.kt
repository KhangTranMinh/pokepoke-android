package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import androidx.compose.runtime.Composable
import com.khangtm.pokepoke.feature.main.api.ShellCover

internal object InAppMessageShellCover : ShellCover {
    @Composable
    override fun Content() = InAppMessageRoute()
}
