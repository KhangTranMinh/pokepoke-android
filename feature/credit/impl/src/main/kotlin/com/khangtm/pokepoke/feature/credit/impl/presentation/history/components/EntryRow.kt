package com.khangtm.pokepoke.feature.credit.impl.presentation.history.components

import androidx.annotation.StringRes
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
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.translation.R
import java.text.DateFormat
import java.util.Date

@Composable
internal fun EntryRow(entry: CreditEntry) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
    val time = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .format(Date(entry.createdAtEpochMillis))
    PokeListItem(
        headline = stringResource(entry.reason.labelRes()),
        modifier = Modifier.semantics(mergeDescendants = true) {},
        supporting = time + "\n" + stringResource(R.string.credit_balance_after, entry.balanceAfter),
        trailing = {
            Text(
                text = if (entry.amount > 0) "+${entry.amount}" else entry.amount.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (entry.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        },
    )
}

@StringRes
private fun CreditReason.labelRes(): Int = when (this) {
    CreditReason.WELCOME -> R.string.credit_reason_welcome
    CreditReason.ADMIN_ADJUST -> R.string.credit_reason_admin_adjust
    CreditReason.QUIZ_CORRECT -> R.string.credit_reason_quiz_correct
    CreditReason.QUIZ_RETRY_CORRECT -> R.string.credit_reason_quiz_retry_correct
    CreditReason.CHAT_QUESTION -> R.string.credit_reason_chat_question
    CreditReason.REWARD_REDEEM -> R.string.credit_reason_reward_redeem
    CreditReason.TOPUP -> R.string.credit_reason_topup
    CreditReason.REFUND -> R.string.credit_reason_refund
    CreditReason.OTHER -> R.string.credit_reason_other
}
