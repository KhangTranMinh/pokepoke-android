package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.securestorage.api.FakeSecureStorageFactory
import com.khangtm.pokepoke.feature.auth.api.BeforeLogoutAction
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokenCache
import com.khangtm.pokepoke.feature.auth.impl.data.remote.AuthApi
import com.khangtm.pokepoke.feature.auth.impl.data.remote.SessionRefresher
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import com.khangtm.pokepoke.feature.auth.impl.data.repository.TestErrorCodeParser
import com.khangtm.pokepoke.feature.auth.impl.network.BearerInterceptor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Before

abstract class AuthUseCaseTestBase {

    internal lateinit var server: MockWebServer
    internal val factory = FakeSecureStorageFactory()
    internal val store = factory.create(AuthRepositoryImpl.STORE_NAME)
    internal val cache = SessionTokenCache(factory)
    internal lateinit var repository: AuthRepositoryImpl
    internal lateinit var login: LoginUseCaseImpl
    internal lateinit var observe: ObserveAuthStateUseCaseImpl
    internal val appScope = CoroutineScope(UnconfinedTestDispatcher())
    internal val session = Session("0190d0f2-aaaa", "ash@example.com", "Ash", 42L)

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        // The real Bearer interceptor, so logout shows the token goes out with the request; 401 handling is not under test here.
        val refresher = SessionRefresher(factory, { error("not used") }, cache, TestErrorCodeParser)
        val bearer = BearerInterceptor(cache, refresher, { error("not used") }, CoroutineScope(UnconfinedTestDispatcher()))
        val api = createTestApiServiceFactory(server.url("/").toString(), setOf(bearer)).create<AuthApi>()
        repository = AuthRepositoryImpl(factory, api, cache, TestErrorCodeParser) { 42L }
        login = LoginUseCaseImpl(repository, emptySet(), appScope)
        observe = ObserveAuthStateUseCaseImpl(repository)
    }

    @After
    fun tearDown() {
        server.close()
    }

    internal fun clearLocally(vararg cleaners: SessionCleaner) = ClearSessionLocallyUseCaseImpl(repository, cleaners.toSet())

    internal fun logout(vararg cleaners: SessionCleaner) = LogoutUseCaseImpl(repository, clearLocally(*cleaners), emptySet())

    internal fun logoutAfter(vararg actions: BeforeLogoutAction) =
        LogoutUseCaseImpl(repository, clearLocally(), actions.toSet())
}

/** [RefreshAccountUseCaseImpl], [GetSessionsUseCaseImpl], [RevokeSessionUseCaseImpl] over the real repository and a MockWebServer (T25e). */
abstract class SessionsUseCaseTestBase {

    internal lateinit var server: MockWebServer
    internal lateinit var repository: AuthRepositoryImpl
    internal val factory = FakeSecureStorageFactory()

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val api = createTestApiServiceFactory(server.url("/").toString()).create<AuthApi>()
        repository = AuthRepositoryImpl(factory, api, SessionTokenCache(factory), TestErrorCodeParser) { 1L }
    }

    @After
    fun tearDown() {
        server.close()
    }
}
