package com.khangtm.pokepoke.feature.quiz.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R
import java.util.Locale

@Composable
internal fun DailyLimit(secondsLeft: Long, onReload: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PokeSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.quiz_daily_limit_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.quiz_daily_limit_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.quiz_countdown, countdown(secondsLeft)),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        // Still here at 0 (offline, or this clock is ahead of the server's): ask by hand.
        if (secondsLeft == 0L) {
            Spacer(Modifier.height(PokeSpacing.sm))
            PokeSecondaryButton(
                text = stringResource(R.string.quiz_reload),
                onClick = onReload,
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth),
            )
        }
    }
}

/** `05:00:09`. */
internal fun countdown(seconds: Long): String =
    String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
