package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.Composable
import com.khangtm.pokepoke.feature.main.api.ShellCover

/** A cover of the shell, so a success is told on any screen. The forced update screen is outside the shell. */
internal object PaymentResultShellCover : ShellCover {
    @Composable
    override fun Content() = PaymentResultRoute()
}
