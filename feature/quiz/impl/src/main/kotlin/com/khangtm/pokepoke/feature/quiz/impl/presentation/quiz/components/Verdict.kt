package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.AnswerState
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun Verdict(revealed: AnswerState.Revealed, name: String) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        Text(
            text = stringResource(if (revealed.isCorrect) R.string.quiz_correct else R.string.quiz_wrong),
            style = MaterialTheme.typography.titleLarge,
            color = if (revealed.isCorrect) correctColors().first else MaterialTheme.colorScheme.error,
        )
        Text(
            text = stringResource(R.string.quiz_answer_is, name),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        if (revealed.creditEarned > 0) {
            Text(
                text = stringResource(R.string.quiz_earned, revealed.creditEarned),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
