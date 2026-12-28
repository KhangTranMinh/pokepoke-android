package com.khangtm.pokepoke.ui.designsystem.icon

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.theme.creditGold

/** The icon of credit, a gold Poké Ball. Decorative: the text next to it says what it is. */
@Composable
fun CreditIcon(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Icon(PokeIcons.Credit, contentDescription = null, modifier = modifier.size(size), tint = creditGold)
}
