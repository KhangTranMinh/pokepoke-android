package com.khangtm.pokepoke.feature.credit.impl.domain

/** Why the balance changed; [OTHER] is a reason this version does not know. */
internal enum class CreditReason {
    WELCOME, ADMIN_ADJUST, QUIZ_CORRECT, QUIZ_RETRY_CORRECT, CHAT_QUESTION, REWARD_REDEEM, TOPUP, REFUND, OTHER,
}

/** [amount] is positive when credit is added, negative when it is spent. */
internal data class CreditEntry(
    val id: Long,
    val amount: Int,
    val balanceAfter: Int,
    val reason: CreditReason,
    val createdAtEpochMillis: Long,
)

/** [nextCursor] is opaque and `null` on the last page. */
internal data class CreditPage(val entries: List<CreditEntry>, val nextCursor: String?)
