package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanAction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionPlan
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planName
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** The names of the benefits are a little wider than one plan. */
internal const val LABEL_WEIGHT = 1.1f

private val Corner = 12.dp

/** The current plan's column is tinted lightly, over the whole height. */
private const val HIGHLIGHT_ALPHA = 0.45f

/**
 * The plans side by side: a column each, one row per benefit with its cells aligned, the button at the bottom. TalkBack
 * reads a cell as benefit, plan and value, so the names on the left are not read by themselves.
 */
@Composable
internal fun PlanTable(
    columns: List<PlanColumn>,
    benefits: List<PlanBenefit>,
    onPress: (PlanColumn) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(PokeSpacing.md)) {
            TableRow(columns, shape = RoundedCornerShape(topStart = Corner, topEnd = Corner), label = {}) { column ->
                PlanHeader(column.offer.plan)
            }
            benefits.forEach { benefit ->
                HorizontalDivider()
                val title = stringResource(benefit.key.title())
                TableRow(
                    columns,
                    label = {
                        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.clearAndSetSemantics {})
                    },
                ) { column ->
                    val value = benefit.valueText(column.offer.plan.id)
                    val description =
                        stringResource(R.string.payment_a11y_cell, title, planName(column.offer.plan.id), value)
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                    )
                }
            }
            TableRow(columns, shape = RoundedCornerShape(bottomStart = Corner, bottomEnd = Corner), label = {}) { column ->
                PlanButton(column, onPress = { onPress(column) })
            }
            if (columns.any { it.offer.action == PlanAction.UPGRADE }) {
                HorizontalDivider(Modifier.padding(top = PokeSpacing.sm))
                UpgradeNote(TextAlign.Start, Modifier.fillMaxWidth().padding(top = PokeSpacing.xs))
            }
        }
    }
}

/** The short name of the plan with its price under it. */
@Composable
private fun PlanHeader(plan: SubscriptionPlan) {
    val name = planName(plan.id)
    val price = planPriceText(plan)
    val description = stringResource(R.string.payment_a11y_pair, name, price)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = description
            heading()
        },
    ) {
        Text(
            text = stringResource(
                if (plan.id == PlanId.YEARLY) R.string.payment_column_yearly else R.string.payment_column_monthly,
            ),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = price,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun UpgradeNote(align: TextAlign, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.payment_upgrade_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = align,
        modifier = modifier,
    )
}

@Composable
private fun TableRow(
    columns: List<PlanColumn>,
    shape: Shape = RectangleShape,
    label: @Composable ColumnScope.() -> Unit,
    cell: @Composable (PlanColumn) -> Unit,
) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.Start) {
        Column(Modifier.weight(LABEL_WEIGHT).padding(vertical = PokeSpacing.sm), content = label)
        columns.forEach { PlanCell(it.isCurrent, shape) { cell(it) } }
    }
}

@Composable
private fun RowScope.PlanCell(highlighted: Boolean, shape: Shape, content: @Composable () -> Unit) {
    val tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = HIGHLIGHT_ALPHA)
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(if (highlighted) Modifier.background(tint, shape) else Modifier)
            .padding(PokeSpacing.sm),
        contentAlignment = Alignment.TopCenter,
    ) {
        content()
    }
}
