package com.khangtm.pokepoke.feature.details.impl.presentation.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing

@Composable
internal fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}
