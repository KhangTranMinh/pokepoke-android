package com.khangtm.pokepoke.business.pokemon.api

enum class StatType(val key: String) {
    HP("hp"), ATTACK("attack"), DEFENSE("defense"), SPECIAL_ATTACK("special-attack"),
    SPECIAL_DEFENSE("special-defense"), SPEED("speed"), UNKNOWN("unknown");

    companion object {
        /** No match → [UNKNOWN]. */
        fun fromKey(key: String): StatType = entries.firstOrNull { it.key == key } ?: UNKNOWN
    }
}
