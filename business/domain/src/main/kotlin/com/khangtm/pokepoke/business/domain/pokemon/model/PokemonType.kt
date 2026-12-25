package com.khangtm.pokepoke.business.domain.pokemon.model

enum class PokemonType(val key: String) {
    NORMAL("normal"), FIRE("fire"), WATER("water"), ELECTRIC("electric"), GRASS("grass"), ICE("ice"),
    FIGHTING("fighting"), POISON("poison"), GROUND("ground"), FLYING("flying"), PSYCHIC("psychic"),
    BUG("bug"), ROCK("rock"), GHOST("ghost"), DRAGON("dragon"), DARK("dark"), STEEL("steel"),
    FAIRY("fairy"), UNKNOWN("unknown");

    companion object {
        /** No match → [UNKNOWN]. */
        fun fromKey(key: String): PokemonType = entries.firstOrNull { it.key == key } ?: UNKNOWN
    }
}
