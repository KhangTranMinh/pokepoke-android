package com.khangtm.pokepoke.feature.auth.impl.data

import com.khangtm.pokepoke.feature.auth.impl.network.BearerInterceptor
import kotlinx.serialization.Serializable
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

/** Pokepoke backend endpoints (backend `docs/api.md` §4.6, §4.9, §4.10, §5) of the session. */
internal interface AuthApi {
    /** No `Authorization` header: the user is signing in, and a 401 here must not end an old session by mistake. */
    @Headers("${BearerInterceptor.SKIP_AUTH_HEADER}: true")
    @POST("v1/auth/google")
    suspend fun loginWithGoogle(@Body body: GoogleLoginRequestDto): LoginResultDto

    /**
     * `200` with a new pair of tokens; the old refresh token stops working. Returns a [Call] so [SessionRefresher] can
     * run it synchronously.
     */
    @Headers("${BearerInterceptor.SKIP_AUTH_HEADER}: true")
    @POST("v1/auth/refresh")
    fun refresh(@Body body: RefreshTokenDto): Call<RefreshResultDto>

    /** `204` with an empty body, also for a token that is no longer valid. No Bearer: the access token may be expired. */
    @Headers("${BearerInterceptor.SKIP_AUTH_HEADER}: true")
    @POST("v1/auth/logout")
    suspend fun logout(@Body body: RefreshTokenDto)

    @GET("v1/me")
    suspend fun me(): UserDto

    @GET("v1/me/sessions")
    suspend fun sessions(): SessionListDto

    /** `204`; a session of another user or one that does not exist is `404 not_found`. */
    @DELETE("v1/me/sessions/{id}")
    suspend fun revokeSession(@Path("id") id: String)
}

@Serializable
internal data class GoogleLoginRequestDto(val idToken: String)

/**
 * Backend `LoginResult`. Phase 1 is always `authenticated`; any other [status] (e.g. `mfa_required` later) is an error
 * for this app version (api.md §8), so [session] and [user] are optional here.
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
