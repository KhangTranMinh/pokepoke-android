package com.khangtm.pokepoke.feature.payment.impl

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.payment.impl.data.repository.PaymentRepositoryImpl
import com.khangtm.pokepoke.feature.payment.impl.data.repository.SubscriptionRepositoryImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CancelSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ChangePlanUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CheckPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.DismissPaymentResultUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.FollowPlanDeadlineUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetCreditPacksUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetPlansUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObservePaymentProgressUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObserveSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.RefreshSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ResumeSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.StartPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.payment.impl.presentation.result.PaymentResultViewModel
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.SubscriptionViewModel
import com.khangtm.pokepoke.feature.payment.impl.presentation.topup.TopUpViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal fun signedIn(userId: String) =
    AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))

/** The real repository and use cases over a fake server, storage and session. */
internal class PaymentHarness(
    val api: FakePaymentApi = FakePaymentApi(),
    /** Kept between two harnesses = the app was closed and opened again. */
    val stores: FakeKeyValueStoreFactory = FakeKeyValueStoreFactory(),
    userId: String? = "u1",
) {
    val auth = FakeAuthSession().apply { if (userId != null) state.value = signedIn(userId) }
    val navigator = FakeNavigator(listOf(MeNavKey, SubscriptionNavKey))
    private val errorCodes = HttpErrorCodeParser { it.ifBlank { null } }
    val repository = PaymentRepositoryImpl(stores, api, errorCodes)
    val subscriptionApi = FakeSubscriptionApi()
    val subscriptions = SubscriptionRepositoryImpl(api, subscriptionApi, errorCodes)
    var now = 0L
    var subscriptionFlag = MutableStateFlow(true)
    var creditRefreshes = 0
    val topUpFlag = MutableStateFlow(true)

    val observeSubscription = ObserveSubscriptionUseCaseImpl(subscriptions, auth.observeAuthState)
    val refreshSubscription = RefreshSubscriptionUseCaseImpl(subscriptions, auth.observeAuthState)
    private val refreshCredit = RefreshCreditUseCase { AppResult.Success(Unit).also { creditRefreshes++ } }
    val check = CheckPaymentUseCaseImpl(repository, auth.observeAuthState, refreshCredit, refreshSubscription, subscriptions)
    val start = StartPaymentUseCaseImpl(repository, auth.observeAuthState, refreshCredit, refreshSubscription)

    val storedPayment get() = stores.create(PaymentRepositoryImpl.STORE_NAME)

    fun viewModel() = TopUpViewModel(
        getCreditPacks = GetCreditPacksUseCaseImpl(repository),
        observePaymentProgress = ObservePaymentProgressUseCaseImpl(repository, auth.observeAuthState),
        startPayment = start,
        checkPayment = check,
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = { feature ->
            require(feature == AppFeature.TOPUP) { "$feature is not asked for" }
            topUpFlag.map { AppResult.Success(it) }
        },
        refreshCredit = { AppResult.Success(Unit) },
    )

    fun resultViewModel() = PaymentResultViewModel(
        observeAuthState = auth.observeAuthState,
        checkPayment = check,
        observePaymentProgress = ObservePaymentProgressUseCaseImpl(repository, auth.observeAuthState),
        dismissPaymentResult = DismissPaymentResultUseCaseImpl(repository),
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
        observeAuthState = auth.observeAuthState,
        refreshCredit = { AppResult.Success(Unit) },
        navigator = navigator,
    )
}
