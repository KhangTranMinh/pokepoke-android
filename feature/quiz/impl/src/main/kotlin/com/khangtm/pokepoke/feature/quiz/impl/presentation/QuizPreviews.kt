package com.khangtm.pokepoke.feature.quiz.impl.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.Quiz
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizDaily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizOption
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

/** Sample states, for the previews and the screenshot tests. */
internal object QuizSamples {
    const val SILHOUETTE_URL = "https://example.invalid/images/quiz/3f9c0a7be21d4c55.png"
    const val ARTWORK_URL = "https://example.invalid/images/artwork/25.png"

    private val quiz = Quiz(
        id = 101,
        imageUrl = SILHOUETTE_URL,
        options = listOf(
            QuizOption(1, "raichu"),
            QuizOption(2, "pikachu"),
            QuizOption(3, "mr-mime"),
            QuizOption(4, "jolteon"),
        ),
        attemptsLeft = 1,
        wrongOptionIds = emptySet(),
    )
    private val daily = QuizDaily(limit = 10, used = 4, resetsAtEpochMillis = 0)
    private val pokemon = PokemonSummary(25, "pikachu", ARTWORK_URL, ARTWORK_URL)

    val playing = QuizUiState(QuizContent.Question(quiz, daily), balance = 30)
    val wrongRetry = QuizUiState(
        QuizContent.Question(quiz.copy(wrongOptionIds = setOf(1)), daily),
        balance = 30,
    )
    val sending = QuizUiState(QuizContent.Question(quiz, daily, AnswerState.Sending(2)), balance = 30)
    val sendFailed = QuizUiState(
        QuizContent.Question(quiz, daily, AnswerState.SendFailed(2, AppError.NoConnection)),
        balance = 30,
    )
    val correct = QuizUiState(
        QuizContent.Question(quiz, daily, AnswerState.Revealed(2, true, 2, pokemon, creditEarned = 10)),
        balance = 40,
    )
    val wrong = QuizUiState(
        QuizContent.Question(quiz, daily, AnswerState.Revealed(1, false, 2, pokemon, creditEarned = 0)),
        balance = 30,
    )
    val dailyLimit = QuizUiState(QuizContent.DailyLimit(5 * 3600 + 9))
    val dailyLimitOver = QuizUiState(QuizContent.DailyLimit(0))
    val noQuiz = QuizUiState(QuizContent.NoQuiz)
    val loading = QuizUiState()
    val error = QuizUiState(QuizContent.Error(AppError.NoConnection))
}

@Composable
private fun Sample(state: QuizUiState, dark: Boolean = false) {
    PokeTheme(dark) { QuizScreen(state, onAction = {}) }
}

@Preview
@Composable
private fun PlayingPreview() = Sample(QuizSamples.playing)

@Preview
@Composable
private fun WrongRetryDarkPreview() = Sample(QuizSamples.wrongRetry, dark = true)

@Preview
@Composable
private fun SendFailedPreview() = Sample(QuizSamples.sendFailed)

@Preview(fontScale = 2f)
@Composable
private fun CorrectLargeTextPreview() = Sample(QuizSamples.correct)

@Preview(locale = "vi")
@Composable
private fun DailyLimitPreview() = Sample(QuizSamples.dailyLimit)

@Preview
@Composable
private fun NoQuizDarkPreview() = Sample(QuizSamples.noQuiz, dark = true)
