package com.khangtm.pokepoke.feature.quiz.impl.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val MaxImageSize = 280.dp
private const val FADE_MILLIS = 400

/** Light in both themes, or a black silhouette would not show in the dark one. */
private val ImageBackground = Color(0xFFF2F2F2)

/**
 * The silhouette, then the coloured image fading in over it once it has loaded ([revealUrl] is null until the answer is
 * known). [revealName] is read by TalkBack only when the coloured image is up, never before.
 *
 * The caller keys this by quiz, so no image of one quiz is ever drawn for the next.
 */
@Composable
internal fun QuizImage(
    silhouetteUrl: String,
    revealUrl: String?,
    revealName: String?,
    modifier: Modifier = Modifier,
) {
    var revealed by remember(revealUrl) { mutableStateOf(false) }
    var silhouetteFailed by remember(silhouetteUrl) { mutableStateOf(false) }
    var revealFailed by remember(revealUrl) { mutableStateOf(false) }
    var attempt by remember(silhouetteUrl) { mutableIntStateOf(0) }
    val fade by animateFloatAsState(if (revealed) 1f else 0f, tween(FADE_MILLIS), label = "reveal")
    val silhouette = stringResource(R.string.quiz_silhouette)
    val description = revealName?.takeIf { revealed } ?: silhouette

    Surface(
        color = ImageBackground,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.widthIn(max = MaxImageSize).fillMaxWidth().aspectRatio(1f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            // One description for both images, on a box of its own so the button below stays reachable.
            Box(Modifier.fillMaxSize().semantics { contentDescription = description }.padding(PokeSpacing.lg)) {
                key(attempt) {
                    AsyncImage(
                        model = silhouetteUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().alpha(1f - fade),
                        onState = { silhouetteFailed = it is AsyncImagePainter.State.Error },
                    )
                    if (revealUrl != null) {
                        AsyncImage(
                            model = revealUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().alpha(fade),
                            onState = {
                                if (it is AsyncImagePainter.State.Success) revealed = true
                                revealFailed = it is AsyncImagePainter.State.Error
                            },
                        )
                    }
                }
            }
            // Without the silhouette there is nothing to play; without the coloured image the reveal never comes.
            if (revealFailed || (silhouetteFailed && revealUrl == null)) {
                PokeSecondaryButton(
                    text = stringResource(R.string.ui_retry),
                    onClick = {
                        silhouetteFailed = false
                        revealFailed = false
                        attempt++
                    },
                    // Dark on the light box, whatever the theme.
                    contentColor = Color.Black,
                    modifier = Modifier.padding(PokeSpacing.xl),
                )
            } else if (revealUrl != null && !revealed) {
                CircularProgressIndicator(Modifier.align(Alignment.BottomEnd).padding(PokeSpacing.md))
            }
        }
    }
}
