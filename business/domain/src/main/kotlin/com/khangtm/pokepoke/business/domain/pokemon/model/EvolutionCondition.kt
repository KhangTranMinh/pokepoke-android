package com.khangtm.pokepoke.business.domain.pokemon.model

data class EvolutionCondition(val trigger: EvolutionTrigger, val minLevel: Int?, val item: String?)

enum class EvolutionTrigger {
    LEVEL_UP, USE_ITEM, TRADE, OTHER;

    companion object {
        /** "level-up", "use-item", "trade"; anything else is [OTHER]. */
        fun fromKey(key: String): EvolutionTrigger = when (key) {
            "level-up" -> LEVEL_UP
            "use-item" -> USE_ITEM
            "trade" -> TRADE
            else -> OTHER
        }
    }
}
