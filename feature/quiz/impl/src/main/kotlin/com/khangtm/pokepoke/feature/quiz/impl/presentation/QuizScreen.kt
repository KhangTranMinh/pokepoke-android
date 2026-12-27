package com.khangtm.pokepoke.feature.quiz.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.quiz.impl.presentation.components.DailyLimit
import com.khangtm.pokepoke.feature.quiz.impl.presentation.components.Question
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun QuizScreen(
    state: QuizUiState,
    onAction: (QuizUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(title = stringResource(R.string.quiz_title), onBack = { onAction(QuizUiAction.Back) })
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when (val content = state.content) {
                QuizContent.Loading -> LoadingState()
                is QuizContent.Error ->
                    ErrorState(error = content.error, onRetry = { onAction(QuizUiAction.Reload) })
                QuizContent.NoQuiz -> EmptyState(
                    title = stringResource(R.string.quiz_no_quiz_title),
                    message = stringResource(R.string.quiz_no_quiz_text),
                )
                is QuizContent.DailyLimit -> DailyLimit(content.secondsLeft) { onAction(QuizUiAction.Reload) }
                // A new quiz starts at the top, and nothing of the last one is kept.
                is QuizContent.Question -> key(content.quiz.id) { Question(content, state.balance, onAction) }
            }
        }
    }
}
