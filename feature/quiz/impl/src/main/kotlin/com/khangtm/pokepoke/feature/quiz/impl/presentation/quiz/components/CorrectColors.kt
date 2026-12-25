package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** Green has no role in the colour scheme: text / border colour and fill, for a light or a dark surface. */
@Composable
internal fun correctColors(): Pair<Color, Color> =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color(0xFF1B6E20) to Color(0xFFD7F0D8)
    } else {
        Color(0xFF8CD990) to Color(0xFF173D1A)
    }
