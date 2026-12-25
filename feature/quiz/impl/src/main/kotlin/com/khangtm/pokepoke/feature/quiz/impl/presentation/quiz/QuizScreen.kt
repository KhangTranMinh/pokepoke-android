package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.feature.quiz.impl.domain.QuizOption
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.ErrorState
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.common.messageText
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokePrimaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R
import java.util.Locale

/** From this font scale the names get a column each, or they would be cut. */
private const val ONE_COLUMN_FONT_SCALE = 1.5f
private val OptionMinHeight = 56.dp
private val OptionIconSize = 20.dp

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

@Composable
private fun DailyLimit(secondsLeft: Long, onReload: () -> Unit) {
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

@Composable
private fun Question(question: QuizContent.Question, balance: Int?, onAction: (QuizUiAction) -> Unit) {
    PreloadImage(question.nextImageUrl)
    val revealed = question.answer as? AnswerState.Revealed
    val name = revealed?.let { PokemonFormat.displayName(it.pokemon.name) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxWidth().padding(PokeSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
        ) {
            Header(question, balance)
            Text(
                text = stringResource(R.string.quiz_question),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            QuizImage(silhouetteUrl = question.quiz.imageUrl, revealUrl = revealed?.pokemon?.imageUrl, revealName = name)
            if (revealed != null && name != null) Verdict(revealed, name)
            Options(question, onAction)
            Footer(question, onAction)
        }
    }
}

/** Fetches the next silhouette into Coil's cache while this quiz is played. */
@Composable
private fun PreloadImage(url: String?) {
    val context = LocalContext.current
    LaunchedEffect(url) {
        if (url != null) SingletonImageLoader.get(context).enqueue(ImageRequest.Builder(context).data(url).build())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(question: QuizContent.Question, balance: Int?) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        Text(
            text = stringResource(R.string.quiz_today, question.daily.used, question.daily.limit),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (balance != null) {
            Text(
                text = stringResource(R.string.quiz_balance, balance),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Verdict(revealed: AnswerState.Revealed, name: String) {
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

private enum class OptionLook { NORMAL, DISABLED, SELECTED, SENDING, CORRECT, WRONG }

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
private fun Options(question: QuizContent.Question, onAction: (QuizUiAction) -> Unit) {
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

/** Green has no role in the colour scheme: text / border colour and fill, for a light or a dark surface. */
@Composable
private fun correctColors(): Pair<Color, Color> =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color(0xFF1B6E20) to Color(0xFFD7F0D8)
    } else {
        Color(0xFF8CD990) to Color(0xFF173D1A)
    }

/** Right and wrong differ by icon, border and spoken state, not only by colour. */
@Composable
private fun OptionButton(name: String, look: OptionLook, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val (green, greenFill) = correctColors()
    val accent = when (look) {
        OptionLook.CORRECT -> green
        OptionLook.WRONG -> scheme.error
        OptionLook.SELECTED, OptionLook.SENDING -> scheme.primary
        OptionLook.NORMAL, OptionLook.DISABLED -> null
    }
    val fill = when (look) {
        OptionLook.CORRECT -> greenFill
        OptionLook.WRONG -> scheme.errorContainer
        OptionLook.SELECTED, OptionLook.SENDING -> scheme.primaryContainer
        OptionLook.NORMAL, OptionLook.DISABLED -> scheme.surfaceContainerLow
    }
    val content = when (look) {
        OptionLook.WRONG -> scheme.onErrorContainer
        OptionLook.SELECTED, OptionLook.SENDING -> scheme.onPrimaryContainer
        OptionLook.DISABLED -> scheme.onSurfaceVariant
        OptionLook.NORMAL, OptionLook.CORRECT -> scheme.onSurface
    }
    val spoken = when (look) {
        OptionLook.CORRECT -> stringResource(R.string.quiz_option_correct)
        OptionLook.WRONG -> stringResource(R.string.quiz_option_wrong)
        OptionLook.SENDING -> stringResource(R.string.quiz_option_sending)
        OptionLook.NORMAL, OptionLook.DISABLED, OptionLook.SELECTED -> null
    }
    Surface(
        onClick = onClick,
        enabled = look == OptionLook.NORMAL,
        modifier = modifier
            .heightIn(min = OptionMinHeight)
            .semantics { if (spoken != null) stateDescription = spoken },
        shape = MaterialTheme.shapes.medium,
        color = fill,
        contentColor = content,
        border = BorderStroke(if (accent == null) 1.dp else 2.dp, accent ?: scheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(PokeSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (look) {
                OptionLook.SENDING -> CircularProgressIndicator(Modifier.size(OptionIconSize), strokeWidth = 2.dp)
                OptionLook.CORRECT ->
                    Icon(PokeIcons.Check, contentDescription = null, Modifier.size(OptionIconSize), tint = green)
                OptionLook.WRONG ->
                    Icon(PokeIcons.Close, contentDescription = null, Modifier.size(OptionIconSize), tint = scheme.error)
                OptionLook.NORMAL, OptionLook.DISABLED, OptionLook.SELECTED -> Unit
            }
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                textDecoration = if (look == OptionLook.WRONG) TextDecoration.LineThrough else null,
            )
        }
    }
}

@Composable
private fun Footer(question: QuizContent.Question, onAction: (QuizUiAction) -> Unit) {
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
