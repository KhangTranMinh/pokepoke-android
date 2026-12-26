package com.khangtm.pokepoke.buildlogic.env

/** Một giá trị config; kiểu lấy từ TOML. `javaType` / `javaLiteral` dùng cho field `BuildConfig`. */
internal sealed interface EnvValue {
    val javaType: String
    val javaLiteral: String

    /** Giá trị dạng chuỗi dùng cho manifest placeholder. */
    val text: String

    data class Str(val value: String) : EnvValue {
        override val javaType get() = "String"
        override val javaLiteral get() = javaStringLiteral(value)
        override val text get() = value
    }

    data class Num(val value: Long) : EnvValue {
        override val javaType get() = "long"
        override val javaLiteral get() = "${value}L"
        override val text get() = value.toString()
    }

    data class Flag(val value: Boolean) : EnvValue {
        override val javaType get() = "boolean"
        override val javaLiteral get() = value.toString()
        override val text get() = value.toString()
    }
}

internal fun javaStringLiteral(value: String): String = buildString {
    append('"')
    for (c in value) {
        when {
            c == '\\' -> append("\\\\")
            c == '"' -> append("\\\"")
            c == '\n' -> append("\\n")
            c == '\r' -> append("\\r")
            c == '\t' -> append("\\t")
            c.code < 0x20 || c.code > 0x7e -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
    }
    append('"')
}
