package com.khangtm.pokepoke.feature.me.impl.presentation.me

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.me.impl.domain.model.AppLanguage
import com.khangtm.pokepoke.feature.me.impl.presentation.me.components.Account
import com.khangtm.pokepoke.feature.me.impl.presentation.me.components.Credit
import com.khangtm.pokepoke.feature.me.impl.presentation.me.components.PaymentHistory
import com.khangtm.pokepoke.feature.me.impl.presentation.me.components.Promotions
import com.khangtm.pokepoke.feature.me.impl.presentation.me.components.ShareUsage
import com.khangtm.pokepoke.feature.me.impl.presentation.me.components.Subscription
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.component.PokeDialog
import com.khangtm.pokepoke.ui.designsystem.component.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.component.PokeRadioDialog
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.MessageEffect
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun MeScreen(
    state: MeUiState,
    onAction: (MeUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(MeUiAction.MessageShown) },
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PokeTopAppBar(title = stringResource(R.string.me_title)) },
        snackbarHost = {
            SnackbarHost(snackbarHostState, Modifier.padding(bottom = LocalShellOverlayPadding.current))
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = LocalShellOverlayPadding.current),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
            ) {
                item(key = "account") { Account(state.auth, state.appearance, onAction) }
                if (state.auth is AuthState.LoggedIn && state.credit != null) {
                    item(key = "credit") { Credit(state.credit, onAction) }
                }
                if (state.auth is AuthState.LoggedIn && state.subscription != null) {
                    item(key = "subscription") { Subscription(state.subscription, onAction) }
                }
                if (state.auth is AuthState.LoggedIn && state.showsPaymentHistory) {
                    item(key = "payment_history") { PaymentHistory(onAction) }
                }
                if (state.auth is AuthState.LoggedIn && state.appearance != null) {
                    item(key = "appearance") {
                        PokeListItem(
                            headline = stringResource(R.string.appearance_title),
                            leadingIcon = PokeIcons.Appearance,
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(MeUiAction.OpenAppearance) },
                        )
                    }
                }
                if (state.auth is AuthState.LoggedIn) {
                    item(key = "sessions") {
                        PokeListItem(
                            headline = stringResource(R.string.me_sessions_title),
                            leadingIcon = PokeIcons.Lock,
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(MeUiAction.OpenSessions) },
                        )
                    }
                }
                item(key = "language") {
                    PokeListItem(
                        headline = stringResource(R.string.me_language),
                        supporting = languageName(state.language),
                        leadingIcon = PokeIcons.Language,
                        onClick = { onAction(MeUiAction.OpenLanguagePicker) },
                    )
                }
                if (state.auth is AuthState.LoggedIn && state.promotions != null) {
                    item(key = "promotions") { Promotions(state.promotions, onAction) }
                }
                item(key = "share_usage") { ShareUsage(state.shareUsage, onAction) }
                item(key = "version") {
                    PokeListItem(
                        headline = stringResource(R.string.me_version),
                        supporting = state.appVersion,
                        leadingIcon = PokeIcons.Info,
                    )
                }
                if (state.auth is AuthState.LoggedIn) {
                    item(key = "logout") {
                        PokeSecondaryButton(
                            text = stringResource(R.string.me_logout),
                            onClick = { onAction(MeUiAction.Logout) },
                            modifier = Modifier.padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm),
                            contentColor = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }

    if (state.showLanguagePicker) {
        PokeRadioDialog(
            title = stringResource(R.string.me_language),
            options = AppLanguage.entries,
            selected = state.language,
            label = { languageName(it) },
            onSelect = { onAction(MeUiAction.SelectLanguage(it)) },
            onDismiss = { onAction(MeUiAction.DismissLanguagePicker) },
        )
    }
    if (state.showLogoutConfirm) {
        PokeDialog(
            title = stringResource(R.string.me_logout_confirm_title),
            text = stringResource(R.string.me_logout_confirm_message),
            confirmText = stringResource(R.string.me_logout),
            onConfirm = { onAction(MeUiAction.ConfirmLogout) },
            dismissText = stringResource(R.string.designsystem_cancel),
            onDismiss = { onAction(MeUiAction.DismissLogout) },
        )
    }
}

@Composable
private fun languageName(language: AppLanguage): String = stringResource(
    when (language) {
        AppLanguage.SYSTEM -> R.string.me_language_system
        AppLanguage.ENGLISH -> R.string.me_language_en
        AppLanguage.VIETNAMESE -> R.string.me_language_vi
    },
)
