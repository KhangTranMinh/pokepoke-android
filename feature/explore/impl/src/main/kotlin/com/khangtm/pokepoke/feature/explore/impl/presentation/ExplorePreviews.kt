package com.khangtm.pokepoke.feature.explore.impl.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.khangtm.pokepoke.ui.common.UiText
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import com.khangtm.pokepoke.ui.designsystem.R as DesignR

/** Made-up cards shared by the previews and the screenshot tests; no feature contributes a card yet. */
internal object ExploreSamples {
    private fun card(id: String, title: String, description: String, action: String) = ExploreCardUiState(
        id, UiText.Raw(title), UiText.Raw(description), UiText.Raw(action), DesignR.drawable.ic_catching_pokemon,
    )

    val loading = ExploreUiState()
    val empty = ExploreUiState(cards = emptyList())
    val cards = ExploreUiState(
        cards = listOf(
            card("quiz", "Who's that Pokémon?", "Look at the silhouette, guess the name and earn credits.", "Play quiz"),
            card("rewards", "Rewards shop", "Trade your credits for trading cards.", "Open the shop"),
            card("collection", "My collection", "The cards you have traded for.", "See collection"),
        ),
        showsLoginHint = true,
    )
    val vietnamese = ExploreUiState(
        cards = listOf(
            card("quiz", "Đố bạn Pokémon nào?", "Nhìn bóng đen, đoán tên, nhận credit.", "Chơi quiz"),
            card("rewards", "Kho quà", "Dùng credit đổi thẻ bài.", "Mở kho quà"),
            card("collection", "Bộ sưu tập", "Những thẻ bạn đã đổi được.", "Xem bộ sưu tập"),
        ),
        showsLoginHint = true,
    )
}

internal class ExploreStateProvider : PreviewParameterProvider<ExploreUiState> {
    override val values = sequenceOf(ExploreSamples.cards, ExploreSamples.loading, ExploreSamples.empty)
}

@PreviewLightDark
@Composable
private fun ExploreScreenPreview(@PreviewParameter(ExploreStateProvider::class) state: ExploreUiState) {
    PokeTheme { ExploreScreen(state = state, onAction = {}) }
}
