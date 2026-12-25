package com.khangtm.pokepoke.feature.profile.impl.presentation.sessions.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.khangtm.pokepoke.feature.auth.api.DeviceSession
import com.khangtm.pokepoke.feature.profile.impl.presentation.sessions.SessionsUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.PokeTextButton
import com.khangtm.pokepoke.ui.translation.R
import java.text.DateFormat
import java.util.Date

private val RowProgressSize = 24.dp

@Composable
internal fun SessionRow(session: DeviceSession, isRevoking: Boolean, onAction: (SessionsUiAction) -> Unit) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
    val lastUsed = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .format(Date(session.lastUsedAtEpochMillis))
    PokeListItem(
        headline = deviceName(session),
        supporting = stringResource(R.string.profile_sessions_last_active, lastUsed),
        trailing = {
            when {
                session.isCurrent -> Text(
                    text = stringResource(R.string.profile_sessions_this_device),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                isRevoking -> {
                    val description = stringResource(R.string.ui_loading)
                    CircularProgressIndicator(
                        modifier = Modifier.size(RowProgressSize).semantics { contentDescription = description },
                        strokeWidth = 2.dp,
                    )
                }
                else -> PokeTextButton(
                    text = stringResource(R.string.profile_logout),
                    onClick = { onAction(SessionsUiAction.Revoke(session)) },
                )
            }
        },
    )
}

@Composable
internal fun deviceName(session: DeviceSession): String =
    session.deviceName.ifBlank { stringResource(R.string.profile_sessions_unknown_device) }
