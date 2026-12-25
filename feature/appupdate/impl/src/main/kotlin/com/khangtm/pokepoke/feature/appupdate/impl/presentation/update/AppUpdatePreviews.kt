package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.khangtm.pokepoke.ui.designsystem.PokeTheme

private const val SAMPLE_URL = "https://play.google.com/store/apps/details?id=com.khangtm.pokepoke"

/** Sample states shared by the previews and the screenshot tests. */
internal object AppUpdateSamples {
    val banner = AppUpdateUiState(availableVersion = "1.7.0", updateUrl = SAMPLE_URL)
    val bannerWithoutUrl = AppUpdateUiState(availableVersion = "1.7.0")
    val required = AppUpdateUiState(isRequired = true, updateUrl = SAMPLE_URL)
    val requiredWithoutUrl = AppUpdateUiState(isRequired = true)
}

internal class AppUpdateStateProvider : PreviewParameterProvider<AppUpdateUiState> {
    override val values = sequenceOf(
        AppUpdateSamples.banner,
        AppUpdateSamples.bannerWithoutUrl,
        AppUpdateSamples.required,
        AppUpdateSamples.requiredWithoutUrl,
    )
}

@PreviewLightDark
@Composable
private fun AppUpdateScreenPreview(@PreviewParameter(AppUpdateStateProvider::class) state: AppUpdateUiState) {
    PokeTheme {
        AppUpdateScreen(state = state, onAction = {}, onUpdate = {}) { Surface(Modifier.fillMaxSize()) {} }
    }
}
