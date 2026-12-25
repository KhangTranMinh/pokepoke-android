package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.AnswerState
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizContent
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizUiAction
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.common.messageText
import com.khangtm.pokepoke.ui.designsystem.PokePrimaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun Footer(question: QuizContent.Question, onAction: (QuizUiAction) -> Unit) {
    when (val answer = question.answer) {
        is AnswerState.Revealed -> {
            PokePrimaryButton(text = stringResource(R.string.quiz_next), onClick = { onAction(QuizUiAction.Next) })
            PokeSecondaryButton(
                text = stringResource(R.string.quiz_view_pokemon),
                onClick = { onAction(QuizUiAction.ViewPokemon) },
            )
        }
        is AnswerState.SendFailed -> {
            Text(
                text = answer.error.messageText().asString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            PokePrimaryButton(text = stringResource(R.string.ui_retry), onClick = { onAction(QuizUiAction.RetrySend) })
        }
        AnswerState.Choosing, is AnswerState.Sending -> if (question.quiz.wrongOptionIds.isNotEmpty()) {
            Text(
                text = stringResource(R.string.quiz_attempts_left, question.quiz.attemptsLeft),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}
