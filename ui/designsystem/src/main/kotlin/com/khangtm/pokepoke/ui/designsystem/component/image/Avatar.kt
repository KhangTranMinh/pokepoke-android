package com.khangtm.pokepoke.ui.designsystem.component.image

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons

/**
 * The user in a circle: the image of the chosen Pokémon, or [initial] when none is chosen. [frameId] is a ring drawn in
 * code (ids of backend `docs/api.md` §20); an id this version does not know draws no ring. Decorative: the name or the
 * row next to it says what it is.
 */
@Composable
fun Avatar(
    imageUrl: String?,
    initial: String,
    frameId: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val ring = frameColors(frameId)
    val width = max(MinRing, size / RING_RATIO)
    Box(modifier.size(size)) {
        val inner = if (ring == null) {
            Modifier.fillMaxSize()
        } else {
            Modifier.fillMaxSize().border(width, Brush.linearGradient(ring), CircleShape).padding(width + RingGap)
        }
        Box(
            // The image is clipped to the circle; a letter needs no clipping.
            (if (imageUrl == null) inner else inner.clip(CircleShape))
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (imageUrl == null) {
                // A preview-sized circle does not grow with the font: its letter follows the circle, or it would be cut.
                val style = if (size < SmallAvatar) {
                    val letter = with(LocalDensity.current) { (size * SMALL_LETTER).toSp() }
                    MaterialTheme.typography.labelLarge.copy(fontSize = letter, lineHeight = letter)
                } else {
                    MaterialTheme.typography.headlineMedium
                }
                Text(text = initial, style = style, color = MaterialTheme.colorScheme.onPrimaryContainer)
            } else {
                RemoteImage(imageUrl, null, Modifier.fillMaxSize().padding(size / IMAGE_INSET_RATIO), ContentScale.Fit)
            }
        }
        // Gold also has a star, so the two frames differ by more than their colour.
        if (frameId == FRAME_GOLD) {
            Icon(
                PokeIcons.Star,
                contentDescription = null,
                tint = GoldStar,
                modifier = Modifier.align(Alignment.BottomEnd).size(size / STAR_RATIO)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
            )
        }
    }
}

private fun frameColors(frameId: String?): List<Color>? = when (frameId) {
    FRAME_BASIC -> listOf(Color(0xFF7C93B8), Color(0xFF3D5A80))
    FRAME_GOLD -> listOf(Color(0xFFF7D36A), Color(0xFFB8860B), Color(0xFFF7D36A))
    else -> null
}

private const val FRAME_BASIC = "basic"
private const val FRAME_GOLD = "gold"
private const val RING_RATIO = 16f
private const val IMAGE_INSET_RATIO = 12f
private const val STAR_RATIO = 3f
private const val SMALL_LETTER = 0.35f
private val GoldStar = Color(0xFF8A6508)
private val MinRing = 3.dp
private val RingGap = 2.dp
private val SmallAvatar = 56.dp
