package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/** The narrowest table that cuts nothing at the standard font size; a larger font needs that much more. */
private val MinTableWidth = 300.dp

/** Side by side where they fit, else one under the other. */
@Composable
internal fun PlanComparison(columns: List<PlanColumn>, benefits: List<PlanBenefit>, onPress: (PlanColumn) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg)) {
        val fontScale = LocalDensity.current.fontScale
        if (maxWidth >= MinTableWidth * fontScale) {
            PlanTable(columns, benefits, onPress)
        } else {
            PlanStack(columns, benefits, onPress)
        }
    }
}
