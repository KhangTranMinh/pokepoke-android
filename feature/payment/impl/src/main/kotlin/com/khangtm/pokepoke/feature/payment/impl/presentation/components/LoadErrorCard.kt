package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.asString
import com.khangtm.pokepoke.ui.state.messageText
import com.khangtm.pokepoke.ui.translation.R

/** A part of a page that could not be loaded; TalkBack reads it when it appears. */
@Composable
internal fun LoadErrorCard(title: String, error: AppError, onRetry: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg).semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(Modifier.padding(PokeSpacing.lg), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(error.messageText().asString())
            PokeSecondaryButton(text = stringResource(R.string.ui_retry), onClick = onRetry)
        }
    }
}
