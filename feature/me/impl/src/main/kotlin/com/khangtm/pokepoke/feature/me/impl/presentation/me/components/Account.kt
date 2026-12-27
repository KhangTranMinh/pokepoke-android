package com.khangtm.pokepoke.feature.me.impl.presentation.me.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.me.impl.presentation.me.AppearanceRow
import com.khangtm.pokepoke.feature.me.impl.presentation.me.MeUiAction
import com.khangtm.pokepoke.ui.designsystem.component.image.Avatar
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R
import java.text.DateFormat
import java.util.Date

private val AccountHeight = 72.dp

private val AvatarSize = 72.dp

@Composable
internal fun Account(auth: AuthState?, appearance: AppearanceRow?, onAction: (MeUiAction) -> Unit) {
    when (auth) {
        null -> Box(Modifier.fillMaxWidth().height(AccountHeight)) { LoadingState() }
        AuthState.LoggedOut -> EmptyState(
            title = stringResource(R.string.me_login_title),
            modifier = Modifier.fillMaxWidth(),
            icon = PokeIcons.Me,
            actionText = stringResource(R.string.me_login_action),
            onAction = { onAction(MeUiAction.Login) },
        )
        is AuthState.LoggedIn -> SignedIn(auth.session, appearance)
    }
}

@Composable
private fun SignedIn(session: Session, appearance: AppearanceRow?) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
    val loggedInAt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .format(Date(session.loggedInAtEpochMillis))
    Column(
        modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        Avatar(
            imageUrl = appearance?.avatarImageUrl,
            initial = session.displayName.take(1).uppercase(),
            frameId = appearance?.frameId,
            size = AvatarSize,
        )
        Text(text = session.displayName, style = MaterialTheme.typography.titleLarge)
        Text(
            text = session.email,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.me_logged_in_at, loggedInAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
