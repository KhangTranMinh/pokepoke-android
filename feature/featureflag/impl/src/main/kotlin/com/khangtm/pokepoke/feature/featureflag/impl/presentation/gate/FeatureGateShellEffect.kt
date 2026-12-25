package com.khangtm.pokepoke.feature.featureflag.impl.presentation.gate

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.ui.common.asString

internal object FeatureGateShellEffect : ShellEffect {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        FeatureGateEffect()
    }
}

/** A toast, not a snackbar: the notice outlives the screen that is being left and the app has no shared snackbar host. */
@Composable
internal fun FeatureGateEffect(viewModel: FeatureGateViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val text = state.message?.text?.asString()
    LaunchedEffect(state.message?.id) {
        if (text != null) {
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
            viewModel.onAction(FeatureGateUiAction.MessageShown)
        }
    }
}
