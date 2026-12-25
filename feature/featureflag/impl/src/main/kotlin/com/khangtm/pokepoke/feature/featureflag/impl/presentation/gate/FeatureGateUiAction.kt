package com.khangtm.pokepoke.feature.featureflag.impl.presentation.gate

internal sealed interface FeatureGateUiAction {
    data object MessageShown : FeatureGateUiAction
}
