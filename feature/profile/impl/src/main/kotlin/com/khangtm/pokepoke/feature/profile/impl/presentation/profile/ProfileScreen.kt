package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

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
import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components.Account
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components.Credit
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components.Promotions
import com.khangtm.pokepoke.feature.profile.impl.presentation.profile.components.ShareUsage
import com.khangtm.pokepoke.ui.common.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.common.MessageEffect
import com.khangtm.pokepoke.ui.designsystem.CreditIcon
import com.khangtm.pokepoke.ui.designsystem.PokeDialog
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.PokeRadioDialog
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun ProfileScreen(
    state: ProfileUiState,
    onAction: (ProfileUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(ProfileUiAction.MessageShown) },
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PokeTopAppBar(title = stringResource(R.string.profile_title)) },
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
                if (state.auth is AuthState.LoggedIn && state.shop != null) {
                    item(key = "shop") {
                        PokeListItem(
                            headline = stringResource(
                                when (state.shop) {
                                    ShopEntry.CREDITS -> R.string.shop_title
                                    ShopEntry.SUBSCRIPTION -> R.string.shop_subscription_title
                                    ShopEntry.ALL -> R.string.profile_shop_all
                                },
                            ),
                            leadingIcon = PokeIcons.Subscription.takeIf { state.shop == ShopEntry.SUBSCRIPTION },
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(ProfileUiAction.OpenShop) },
                            leading = if (state.shop == ShopEntry.SUBSCRIPTION) null else ({ CreditIcon() }),
                        )
                    }
                }
                if (state.auth is AuthState.LoggedIn && state.appearance != null) {
                    item(key = "appearance") {
                        PokeListItem(
                            headline = stringResource(R.string.appearance_title),
                            leadingIcon = PokeIcons.Appearance,
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(ProfileUiAction.OpenAppearance) },
                        )
                    }
                }
                if (state.auth is AuthState.LoggedIn) {
                    item(key = "sessions") {
                        PokeListItem(
                            headline = stringResource(R.string.profile_sessions_title),
                            leadingIcon = PokeIcons.Lock,
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(ProfileUiAction.OpenSessions) },
                        )
                    }
                }
                item(key = "language") {
                    PokeListItem(
                        headline = stringResource(R.string.profile_language),
                        supporting = languageName(state.language),
                        leadingIcon = PokeIcons.Language,
                        onClick = { onAction(ProfileUiAction.OpenLanguagePicker) },
                    )
                }
                if (state.auth is AuthState.LoggedIn && state.promotions != null) {
                    item(key = "promotions") { Promotions(state.promotions, onAction) }
                }
                item(key = "share_usage") { ShareUsage(state.shareUsage, onAction) }
                item(key = "version") {
                    PokeListItem(
                        headline = stringResource(R.string.profile_version),
                        supporting = state.appVersion,
                        leadingIcon = PokeIcons.Info,
                    )
                }
                if (state.auth is AuthState.LoggedIn) {
                    item(key = "logout") {
                        PokeSecondaryButton(
                            text = stringResource(R.string.profile_logout),
                            onClick = { onAction(ProfileUiAction.Logout) },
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
            title = stringResource(R.string.profile_language),
            options = AppLanguage.entries,
            selected = state.language,
            label = { languageName(it) },
            onSelect = { onAction(ProfileUiAction.SelectLanguage(it)) },
            onDismiss = { onAction(ProfileUiAction.DismissLanguagePicker) },
        )
    }
    if (state.showLogoutConfirm) {
        PokeDialog(
            title = stringResource(R.string.profile_logout_confirm_title),
            text = stringResource(R.string.profile_logout_confirm_message),
            confirmText = stringResource(R.string.profile_logout),
            onConfirm = { onAction(ProfileUiAction.ConfirmLogout) },
            dismissText = stringResource(R.string.designsystem_cancel),
            onDismiss = { onAction(ProfileUiAction.DismissLogout) },
        )
    }
}

@Composable
private fun languageName(language: AppLanguage): String = stringResource(
    when (language) {
        AppLanguage.SYSTEM -> R.string.profile_language_system
        AppLanguage.ENGLISH -> R.string.profile_language_en
        AppLanguage.VIETNAMESE -> R.string.profile_language_vi
    },
)
