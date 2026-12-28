package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostResponse
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

private val PreviewHostApi = object : HostApi {
    override suspend fun send(method: String, path: String, body: String?) =
        HostResponse(200, """{"items":[],"discountPercent":0,"creditBalance":20}""")
}

@PreviewLightDark
@Composable
private fun RewardsPreview() {
    PokeTheme {
        RewardsScreen(RewardsUiState("rewards"), PreviewHostApi, onAction = {}, remember { SnackbarHostState() }, showBadge = true)
    }
}
