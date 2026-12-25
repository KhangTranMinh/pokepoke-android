package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizOption
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.AnswerState
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizContent
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing

/** From this font scale the names get a column each, or they would be cut. */
private const val ONE_COLUMN_FONT_SCALE = 1.5f

internal enum class OptionLook { NORMAL, DISABLED, SELECTED, SENDING, CORRECT, WRONG }

private fun QuizContent.Question.lookOf(option: QuizOption): OptionLook {
    val wrong = option.id in quiz.wrongOptionIds
    return when (val answer = answer) {
        AnswerState.Choosing -> if (wrong) OptionLook.WRONG else OptionLook.NORMAL
        is AnswerState.Sending -> when {
            option.id == answer.optionId -> OptionLook.SENDING
            wrong -> OptionLook.WRONG
            else -> OptionLook.DISABLED
        }
        is AnswerState.SendFailed -> when {
            option.id == answer.optionId -> OptionLook.SELECTED
            wrong -> OptionLook.WRONG
            else -> OptionLook.DISABLED
        }
        is AnswerState.Revealed -> when {
            option.id == answer.correctOptionId -> OptionLook.CORRECT
            wrong || option.id == answer.chosenOptionId -> OptionLook.WRONG
            else -> OptionLook.DISABLED
        }
    }
}

/** Two columns in the server's order, one with a large font. */
@Composable
internal fun Options(question: QuizContent.Question, onAction: (QuizUiAction) -> Unit) {
    val columns = if (LocalDensity.current.fontScale >= ONE_COLUMN_FONT_SCALE) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(PokeSpacing.md)) {
        question.quiz.options.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
            ) {
                row.forEach { option ->
                    OptionButton(
                        name = PokemonFormat.displayName(option.name),
                        look = question.lookOf(option),
                        onClick = { onAction(QuizUiAction.Choose(option.id)) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
