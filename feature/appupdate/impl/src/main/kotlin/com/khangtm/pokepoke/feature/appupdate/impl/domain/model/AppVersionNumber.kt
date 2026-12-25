package com.khangtm.pokepoke.feature.appupdate.impl.domain.model

/** The numeric `MAJOR.MINOR.PATCH` of a version name; a suffix is not part of it (backend `docs/api.md` §12.2). */
internal data class AppVersionNumber(val major: Long, val minor: Long, val patch: Long) : Comparable<AppVersionNumber> {
    override fun compareTo(other: AppVersionNumber): Int =
        compareValuesBy(this, other, AppVersionNumber::major, AppVersionNumber::minor, AppVersionNumber::patch)
}

private val VERSION = Regex("""(\d+)\.(\d+)\.(\d+)(?:[-+].*)?""")

/** Null when [text] is not `X.Y.Z`, `X.Y.Z-suffix` or `X.Y.Z+build`: an invalid version never gates anything. */
internal fun parseAppVersion(text: String?): AppVersionNumber? {
    val match = text?.let(VERSION::matchEntire) ?: return null
    val (major, minor, patch) = match.destructured
    return AppVersionNumber(
        major = major.toLongOrNull() ?: return null,
        minor = minor.toLongOrNull() ?: return null,
        patch = patch.toLongOrNull() ?: return null,
    )
}
