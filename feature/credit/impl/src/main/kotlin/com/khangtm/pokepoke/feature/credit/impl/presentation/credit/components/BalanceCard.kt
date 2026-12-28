package com.khangtm.pokepoke.feature.credit.impl.presentation.credit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.ui.designsystem.CreditIcon
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** TalkBack reads it as one: label, number and, when it is so, that it is out of date. */
@Composable
internal fun BalanceCard(balance: CreditBalance, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg).semantics(mergeDescendants = true) {},
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = stringResource(R.string.credit_your_balance), style = MaterialTheme.typography.bodyMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
            ) {
                CreditIcon(size = 36.dp)
                Text(text = balance.balance.toString(), style = MaterialTheme.typography.displaySmall)
            }
            if (balance.isStale) {
                Text(
                    text = stringResource(R.string.credit_not_updated),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
