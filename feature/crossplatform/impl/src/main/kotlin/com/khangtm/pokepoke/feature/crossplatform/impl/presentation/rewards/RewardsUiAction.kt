package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

/** The four callbacks of the page (`HostCallbacks`), and the message of the app over it. */
internal sealed interface RewardsUiAction {
    data object Close : RewardsUiAction
    data object OpenTopup : RewardsUiAction
    data class CreditChanged(val balance: Int) : RewardsUiAction
    data class ScreenViewed(val screen: String) : RewardsUiAction
    data object MessageShown : RewardsUiAction
}
