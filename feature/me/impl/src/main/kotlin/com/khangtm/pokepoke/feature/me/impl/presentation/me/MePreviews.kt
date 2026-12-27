package com.khangtm.pokepoke.feature.me.impl.presentation.me

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.me.impl.domain.model.AppLanguage
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

/** Sample states shared by the previews and the screenshot tests. */
internal object MeSamples {
    /** 2026-01-02 03:04 UTC. */
    const val LOGGED_IN_AT = 1_767_323_040_000L

    private val base = MeUiState(appVersion = "1.0.0 (1)")

    val loading = base
    val loggedIn = base.copy(auth = AuthState.LoggedIn(Session("0190d0f2-1", "ash@example.com", "Ash Ketchum", LOGGED_IN_AT)))
    val loggedOut = base.copy(auth = AuthState.LoggedOut)
    val credit = loggedIn.copy(credit = CreditRow(CreditBalance(70, isStale = false)))
    val creditStale = loggedIn.copy(credit = CreditRow(CreditBalance(70, isStale = true)))
    val shareUsageOff = loggedOut.copy(shareUsage = false)
    val languageDialog = loggedIn.copy(language = AppLanguage.VIETNAMESE, showLanguagePicker = true)
    val logoutDialog = loggedIn.copy(showLogoutConfirm = true)
    val appearance = loggedIn.copy(appearance = AppearanceRow(frameId = "gold"))
    val promotions = loggedIn.copy(promotions = PromotionsRow(enabled = true))
}

internal class MeStateProvider : PreviewParameterProvider<MeUiState> {
    override val values = sequenceOf(
        MeSamples.loading,
        MeSamples.loggedIn,
        MeSamples.credit,
        MeSamples.creditStale,
        MeSamples.loggedOut,
        MeSamples.shareUsageOff,
        MeSamples.languageDialog,
        MeSamples.logoutDialog,
        MeSamples.appearance,
        MeSamples.promotions,
    )
}

@PreviewLightDark
@Composable
private fun MeScreenPreview(@PreviewParameter(MeStateProvider::class) state: MeUiState) {
    PokeTheme { MeScreen(state = state, onAction = {}, snackbarHostState = remember { SnackbarHostState() }) }
}
