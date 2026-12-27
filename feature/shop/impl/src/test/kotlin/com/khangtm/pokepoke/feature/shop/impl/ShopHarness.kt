package com.khangtm.pokepoke.feature.shop.impl

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.impl.data.repository.ShopRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.data.repository.SubscriptionRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CancelSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ChangePlanUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.FollowPlanDeadlineUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetPlansUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObserveSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.RefreshSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ResumeSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.presentation.shop.ShopViewModel
import com.khangtm.pokepoke.feature.shop.impl.presentation.subscription.SubscriptionViewModel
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
    private val errorCodes = HttpErrorCodeParser { it.ifBlank { null } }
    val repository = ShopRepositoryImpl(stores, api, errorCodes)
    val subscriptionApi = FakeSubscriptionApi()
    val subscriptions = SubscriptionRepositoryImpl(api, subscriptionApi, errorCodes)
    var now = 0L
    var subscriptionFlag = MutableStateFlow(true)
    var creditRefreshes = 0
    val balance = MutableStateFlow(CreditBalance(120, isStale = false))
    val balanceFlag = MutableStateFlow(true)

    val observeSubscription = ObserveSubscriptionUseCaseImpl(subscriptions, auth.observeAuthState)
    val refreshSubscription = RefreshSubscriptionUseCaseImpl(subscriptions, auth.observeAuthState)
    private val refreshCredit = RefreshCreditUseCase { AppResult.Success(Unit).also { creditRefreshes++ } }
    val check = CheckPaymentUseCaseImpl(repository, auth.observeAuthState, refreshCredit, refreshSubscription, subscriptions)
    val start = StartPaymentUseCaseImpl(repository, auth.observeAuthState, refreshCredit, refreshSubscription)

    val storedPayment get() = stores.create(ShopRepositoryImpl.STORE_NAME)

    fun viewModel() = ShopViewModel(
        getCreditPacks = GetCreditPacksUseCaseImpl(repository),
        observePaymentProgress = ObservePaymentProgressUseCaseImpl(repository, auth.observeAuthState),
        startPayment = start,
        checkPayment = check,
        dismissPaymentResult = DismissPaymentResultUseCaseImpl(repository),
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = { feature ->
            val flag = if (feature == AppFeature.SUBSCRIPTION) subscriptionFlag else balanceFlag
            flag.map { AppResult.Success(it) }
        },
        observeCreditBalance = { balance.map { AppResult.Success(it) } },
        refreshCredit = { AppResult.Success(Unit) },
        navigator = navigator,
    )

    fun subscriptionViewModel() = SubscriptionViewModel(
        getPlans = GetPlansUseCaseImpl(subscriptions),
        observeSubscription = observeSubscription,
        refreshSubscription = refreshSubscription,
        cancelSubscription = CancelSubscriptionUseCaseImpl(subscriptions, auth.observeAuthState),
        resumeSubscription = ResumeSubscriptionUseCaseImpl(subscriptions, auth.observeAuthState),
        changePlan = ChangePlanUseCaseImpl(subscriptions, auth.observeAuthState),
        followPlanDeadline = FollowPlanDeadlineUseCaseImpl(observeSubscription, refreshSubscription) { now },
        observePaymentProgress = ObservePaymentProgressUseCaseImpl(repository, auth.observeAuthState),
        startPayment = start,
        checkPayment = check,
        dismissPaymentResult = DismissPaymentResultUseCaseImpl(repository),
        observeAuthState = auth.observeAuthState,
        refreshCredit = { AppResult.Success(Unit) },
        navigator = navigator,
    )
}
