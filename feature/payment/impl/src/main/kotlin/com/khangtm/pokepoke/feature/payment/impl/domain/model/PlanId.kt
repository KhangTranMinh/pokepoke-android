package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** The plans this app can name; [id] is what the server calls them. */
internal enum class PlanId(val id: String) {
    MONTHLY("monthly"),
    YEARLY("yearly"),
    ;

    companion object {
        /** Null for a plan this version does not know. */
        fun of(id: String?): PlanId? = entries.firstOrNull { it.id == id }
    }
}
