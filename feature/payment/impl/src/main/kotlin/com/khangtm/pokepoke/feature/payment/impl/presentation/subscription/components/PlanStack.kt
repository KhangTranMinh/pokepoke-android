package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanAction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** For a screen too narrow for the table: the plans one under the other, each with its own benefits. */
@Composable
internal fun PlanStack(
    columns: List<PlanColumn>,
    benefits: List<PlanBenefit>,
    onPress: (PlanColumn) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PokeSpacing.md)) {
        columns.forEach { column ->
            val colors = if (column.isCurrent) {
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            } else {
                CardDefaults.cardColors()
            }
            Card(Modifier.fillMaxWidth(), colors = colors) {
                Column(Modifier.padding(PokeSpacing.lg), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
                    val name = planName(column.offer.plan.id)
                    Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Text(planPriceText(column.offer.plan), style = MaterialTheme.typography.bodyLarge)
                    benefits.forEach { benefit ->
                        val title = stringResource(benefit.key.title())
                        val value = benefit.valueText(column.offer.plan.id)
                        val description = stringResource(R.string.payment_a11y_cell, title, name, value)
                        Text(
                            text = stringResource(R.string.payment_tier, title, value),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                        )
                    }
                    PlanButton(column, onPress = { onPress(column) })
                    if (column.offer.action == PlanAction.UPGRADE) UpgradeNote(TextAlign.Start)
                }
            }
        }
    }
}
