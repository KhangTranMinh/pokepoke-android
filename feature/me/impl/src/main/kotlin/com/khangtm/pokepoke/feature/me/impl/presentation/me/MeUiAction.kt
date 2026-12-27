package com.khangtm.pokepoke.feature.me.impl.presentation.me

import com.khangtm.pokepoke.feature.me.impl.domain.model.AppLanguage

internal sealed interface MeUiAction {
    data object Login : MeUiAction
    data object OpenSessions : MeUiAction
    data object OpenSubscription : MeUiAction
    data object OpenPaymentHistory : MeUiAction
    data object OpenAppearance : MeUiAction

    /** The tab came to the front: the balance is loaded again. */
    data object Shown : MeUiAction
    data object OpenCredit : MeUiAction
    data class SetShareUsage(val enabled: Boolean) : MeUiAction
    data class SetPromotions(val enabled: Boolean) : MeUiAction
    data object OpenLanguagePicker : MeUiAction
    data class SelectLanguage(val language: AppLanguage) : MeUiAction
    data object DismissLanguagePicker : MeUiAction
    data object Logout : MeUiAction
    data object ConfirmLogout : MeUiAction
    data object DismissLogout : MeUiAction
    data object MessageShown : MeUiAction
}
