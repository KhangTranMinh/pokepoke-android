package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

/** The four callbacks of the page (`HostCallbacks`). */
internal sealed interface CrossPlatformDemoUiAction {
    data object Close : CrossPlatformDemoUiAction
    data object OpenTopup : CrossPlatformDemoUiAction
    data class CreditChanged(val balance: Int) : CrossPlatformDemoUiAction
    data class ScreenViewed(val screen: String) : CrossPlatformDemoUiAction
}
