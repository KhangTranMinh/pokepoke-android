package com.khangtm.pokepoke.business.domain.pokemon.model

data class EvolutionCondition(val trigger: EvolutionTrigger, val minLevel: Int?, val item: String?)

enum class EvolutionTrigger(val key: String) {
    LEVEL_UP("level-up"), USE_ITEM("use-item"), TRADE("trade"), OTHER("other");

    companion object {
        /** "level-up", "use-item", "trade"; anything else is [OTHER]. */
        fun fromKey(key: String): EvolutionTrigger = entries.firstOrNull { it.key == key } ?: OTHER
    }
}
