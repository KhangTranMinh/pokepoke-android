package com.khangtm.pokepoke.feature.credit.impl.presentation.history.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.core.os.ConfigurationCompat
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import com.khangtm.pokepoke.ui.designsystem.component.PokeSplitRow
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.theme.creditGain
import com.khangtm.pokepoke.ui.translation.R
import java.text.DateFormat
import java.util.Date

/** Two lines: why and how much; when, and what the balance was after it. */
@Composable
internal fun EntryRow(entry: CreditEntry) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
    val time = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .format(Date(entry.createdAtEpochMillis))
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm),
    ) {
        PokeSplitRow(
            start = { Text(stringResource(entry.reason.labelRes()), style = MaterialTheme.typography.bodyLarge) },
            end = {
                Text(
                    text = if (entry.amount > 0) "+${entry.amount}" else entry.amount.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (entry.amount > 0) creditGain else MaterialTheme.colorScheme.onSurface,
                )
            },
        )
        PokeSplitRow(
            start = { Text(time, style = MaterialTheme.typography.bodyMedium, color = muted) },
            end = {
                Text(
                    text = stringResource(R.string.credit_balance_after, entry.balanceAfter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                )
            },
        )
    }
}

@StringRes
private fun CreditReason.labelRes(): Int = when (this) {
    CreditReason.WELCOME -> R.string.credit_reason_welcome
    CreditReason.ADMIN_ADJUST -> R.string.credit_reason_admin_adjust
    CreditReason.QUIZ_CORRECT -> R.string.credit_reason_quiz_correct
    CreditReason.QUIZ_RETRY_CORRECT -> R.string.credit_reason_quiz_retry_correct
    CreditReason.CHATBOT_QUESTION -> R.string.credit_reason_chatbot_question
    CreditReason.REWARD_REDEEM -> R.string.credit_reason_reward_redeem
    CreditReason.TOPUP -> R.string.credit_reason_topup
    CreditReason.REFUND -> R.string.credit_reason_refund
    CreditReason.OTHER -> R.string.credit_reason_other
}
