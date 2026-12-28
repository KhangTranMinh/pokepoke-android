package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/** The box of one piece of news about a payment; TalkBack reads it when it changes. */
@Composable
internal fun PaymentCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg).semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(Modifier.padding(PokeSpacing.lg), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
