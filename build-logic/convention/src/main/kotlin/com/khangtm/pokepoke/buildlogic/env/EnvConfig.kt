package com.khangtm.pokepoke.buildlogic.env

/** Kết quả đọc `config.toml` + `secrets.example.toml`: đã gộp, đã kiểm tra mọi luật không cần `secrets.toml`. */
internal data class EnvConfig(
    /** flavor -> (key -> giá trị) của `config.toml` sau khi gộp `[common]` + ghi đè. */
    val values: Map<String, Map<String, EnvValue>>,
    /** Bộ key secret bắt buộc (key của `secrets.example.toml`; mọi flavor giống nhau). */
    val secretKeys: Set<String>,
)

/** Manifest placeholder của một flavor: mọi key của `config.toml` (secret không bao giờ có mặt ở đây). */
internal fun EnvConfig.placeholders(flavor: String): Map<String, String> =
    values.getValue(flavor).mapValues { it.value.text }

internal class EnvConfigException(message: String) : RuntimeException(message)
