package com.khangtm.pokepoke.feature.credit.impl.domain.model

/** Why the balance changed; [OTHER] is a reason this version does not know. */
internal enum class CreditReason {
    WELCOME, ADMIN_ADJUST, QUIZ_CORRECT, QUIZ_RETRY_CORRECT, CHATBOT_QUESTION, REWARD_REDEEM, TOPUP, REFUND, OTHER,
}

/** [amount] is positive when credit is added, negative when it is spent. */
internal data class CreditEntry(
    val id: Long,
    val amount: Int,
    val balanceAfter: Int,
    val reason: CreditReason,
    val createdAtEpochMillis: Long,
)
