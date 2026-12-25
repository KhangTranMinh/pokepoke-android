package com.khangtm.pokepoke.feature.profile.impl.presentation.sessions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.profile.impl.presentation.sessions.components.SessionRow
import com.khangtm.pokepoke.feature.profile.impl.presentation.sessions.components.deviceName
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.ErrorState
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.common.MessageEffect
import com.khangtm.pokepoke.ui.designsystem.PokeDialog
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun SessionsScreen(
    state: SessionsUiState,
    onAction: (SessionsUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(SessionsUiAction.MessageShown) },
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.profile_sessions_title),
                onBack = { onAction(SessionsUiAction.Back) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when (val content = state.content) {
                SessionsContent.Loading -> LoadingState()
                is SessionsContent.Error -> ErrorState(error = content.error, onRetry = { onAction(SessionsUiAction.Retry) })
                SessionsContent.Empty -> EmptyState(
                    title = stringResource(R.string.profile_sessions_empty),
                    icon = PokeIcons.Lock,
                )
                is SessionsContent.Items -> LazyColumn(
                    modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxWidth(),
                ) {
                    items(content.sessions, key = { it.id }) { session ->
                        SessionRow(session, isRevoking = session.id == state.revokingId, onAction = onAction)
                    }
                }
            }
        }
    }

    state.confirmRevoke?.let { session ->
        val name = deviceName(session)
        PokeDialog(
            title = stringResource(R.string.profile_sessions_revoke_title, name),
            text = stringResource(R.string.profile_sessions_revoke_message, name),
            confirmText = stringResource(R.string.profile_logout),
            onConfirm = { onAction(SessionsUiAction.ConfirmRevoke) },
            dismissText = stringResource(R.string.designsystem_cancel),
            onDismiss = { onAction(SessionsUiAction.DismissRevoke) },
        )
    }
}
