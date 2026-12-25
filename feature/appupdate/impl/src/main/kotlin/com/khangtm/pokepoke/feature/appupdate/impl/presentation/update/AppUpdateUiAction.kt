package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

internal sealed interface AppUpdateUiAction {
    data object DismissBanner : AppUpdateUiAction
}
