package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.AnswerState
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizContent
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun Question(question: QuizContent.Question, balance: Int?, onAction: (QuizUiAction) -> Unit) {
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
