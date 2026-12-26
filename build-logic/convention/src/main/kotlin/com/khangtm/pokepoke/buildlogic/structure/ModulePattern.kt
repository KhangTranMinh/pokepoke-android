package com.khangtm.pokepoke.buildlogic.structure

private fun segmentsOf(value: String): List<String> = value.split(':').filter { it.isNotEmpty() }

/**
 * Matches a project [path] against a [pattern], segment by segment (segments are separated by `:`).
 * `*` matches exactly one segment, `**` matches one or more, anything else must be equal.
 * No wildcard at all means an exact match.
 */
internal fun matches(pattern: String, path: String): Boolean =
    matchSegments(segmentsOf(pattern), 0, segmentsOf(path), 0)

private fun matchSegments(pattern: List<String>, pi: Int, path: List<String>, si: Int): Boolean {
    if (pi == pattern.size) return si == path.size
    return when (pattern[pi]) {
        "**" -> (si + 1..path.size).any { matchSegments(pattern, pi + 1, path, it) }
        "*" -> si < path.size && matchSegments(pattern, pi + 1, path, si + 1)
        else -> si < path.size && pattern[pi] == path[si] && matchSegments(pattern, pi + 1, path, si + 1)
    }
}

internal fun hasWildcard(value: String) = segmentsOf(value).any { it == "*" || it == "**" }
