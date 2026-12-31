package com.khangtm.pokepoke.feature.auth.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class GoogleLoginRequestDto(val idToken: String)

/**
 * Backend `LoginResult`. Phase 1 is always `authenticated`; any other [status] (e.g. `mfa_required` later) is an error
 * for this app version (backend docs), so [session] and [user] are optional here.
 */
@Serializable
internal data class LoginResultDto(
    val status: String,
    val session: SessionDto? = null,
    val user: UserDto? = null,
)

@Serializable
internal data class SessionDto(
    val accessToken: String,
    val accessTokenExpiresAt: String,
    val refreshToken: String,
    val refreshTokenExpiresAt: String,
)

/** Body of `POST v1/auth/refresh` and `POST v1/auth/logout`. */
@Serializable
internal data class RefreshTokenDto(val refreshToken: String)

@Serializable
internal data class RefreshResultDto(val session: SessionDto)

@Serializable
internal data class UserDto(val id: String, val email: String, val displayName: String)

@Serializable
internal data class SessionListDto(val items: List<DeviceSessionDto>)

/** Times are ISO-8601 (`2026-12-01T08:00:00Z`). */
@Serializable
internal data class DeviceSessionDto(
    val id: String,
    val deviceName: String,
    val createdAt: String,
    val lastUsedAt: String,
    val current: Boolean = false,
)
