package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostResponse
import com.khangtm.pokepoke.ui.designsystem.PokeTheme

private val PreviewHostApi = object : HostApi {
    override suspend fun send(method: String, path: String, body: String?) = HostResponse(200, "{}")
}

@PreviewLightDark
@Composable
private fun CrossPlatformDemoPreview() {
    PokeTheme { CrossPlatformDemoScreen(CrossPlatformDemoUiState(), PreviewHostApi, onAction = {}) }
}
