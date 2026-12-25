package com.khangtm.pokepoke.feature.featureflag.impl.presentation

internal sealed interface FeatureGateUiAction {
    data object MessageShown : FeatureGateUiAction
}
