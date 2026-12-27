package com.khangtm.pokepoke.feature.shop.impl

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.impl.data.repository.ShopRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.presentation.ShopViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal fun signedIn(userId: String) =
    AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))

/** The real repository and use cases over a fake server, storage and session. */
internal class ShopHarness(
    val api: FakeShopApi = FakeShopApi(),
    /** Kept between two harnesses = the app was closed and opened again. */
    val stores: FakeKeyValueStoreFactory = FakeKeyValueStoreFactory(),
    userId: String? = "u1",
) {
    val auth = FakeAuthSession().apply { if (userId != null) state.value = signedIn(userId) }
    val navigator = FakeNavigator(listOf(ProfileNavKey, ShopNavKey))
    val repository = ShopRepositoryImpl(stores, api, HttpErrorCodeParser.None)
    var creditRefreshes = 0
    val balance = MutableStateFlow(CreditBalance(120, isStale = false))
    val balanceFlag = MutableStateFlow(true)

    val check = CheckPaymentUseCaseImpl(repository, auth.observeAuthState) { AppResult.Success(Unit).also { creditRefreshes++ } }
    val start = StartPaymentUseCaseImpl(repository, auth.observeAuthState) { AppResult.Success(Unit).also { creditRefreshes++ } }

    val storedPayment get() = stores.create(ShopRepositoryImpl.STORE_NAME)

    fun viewModel() = ShopViewModel(
        getCreditPacks = GetCreditPacksUseCaseImpl(repository),
        observePaymentProgress = ObservePaymentProgressUseCaseImpl(repository, auth.observeAuthState),
        startPayment = start,
        checkPayment = check,
        dismissPaymentResult = DismissPaymentResultUseCaseImpl(repository),
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = { balanceFlag.map { AppResult.Success(it) } },
        observeCreditBalance = { balance.map { AppResult.Success(it) } },
        refreshCredit = { AppResult.Success(Unit) },
        navigator = navigator,
    )
}
