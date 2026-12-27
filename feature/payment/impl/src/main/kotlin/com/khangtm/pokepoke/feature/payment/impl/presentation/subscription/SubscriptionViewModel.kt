package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey
import com.khangtm.pokepoke.feature.payment.impl.domain.awaitOwnerGone
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CurrentPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentPlans
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CancelSubscriptionUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ChangePlanUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.FollowPlanDeadlineUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetPlansUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObserveSubscriptionUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.RefreshSubscriptionUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ResumeSubscriptionUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentFlow
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.ui.common.toUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class SubscriptionViewModel @Inject constructor(
    private val getPlans: GetPlansUseCase,
    observeSubscription: ObserveSubscriptionUseCase,
    private val refreshSubscription: RefreshSubscriptionUseCase,
    private val cancelSubscription: CancelSubscriptionUseCase,
    private val resumeSubscription: ResumeSubscriptionUseCase,
    private val changePlan: ChangePlanUseCase,
    private val followPlanDeadline: FollowPlanDeadlineUseCase,
    observePaymentProgress: ObservePaymentProgressUseCase,
    startPayment: StartPaymentUseCase,
    checkPayment: CheckPaymentUseCase,
    dismissPaymentResult: DismissPaymentResultUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    refreshCredit: RefreshCreditUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    private val payments = PaymentFlow(
        viewModelScope, observePaymentProgress, startPayment, checkPayment, dismissPaymentResult, refreshCredit,
    )

    private var plans: PaymentPlans? = null
    private var current: CurrentPlan? = null
    private var loadError: AppError? = null

    private var loading: Job? = null
    private var deadline: Job? = null

    init {
        viewModelScope.launch {
            observeAuthState.awaitOwnerGone()
            payments.stop()
            deadline?.cancel()
            navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
        }
        viewModelScope.launch {
            payments.state.collect { payment -> _uiState.update { it.copy(payment = payment) } }
        }
        viewModelScope.launch {
            observeSubscription().collect { result ->
                if (result is AppResult.Success) current = result.value
                showContent()
            }
        }
    }

    fun onAction(action: SubscriptionUiAction) {
        when (action) {
            SubscriptionUiAction.OpenTransactions -> navigator.execute(NavRequest.Push(TransactionsNavKey))
            SubscriptionUiAction.Back -> navigator.goBack()
            SubscriptionUiAction.Reload -> load()
            SubscriptionUiAction.Resumed -> onResumed()
            SubscriptionUiAction.Paused -> deadline?.cancel()
            is SubscriptionUiAction.Payment -> onPaymentAction(action.action)
            SubscriptionUiAction.Cancel -> if (!_uiState.value.isWorking) {
                _uiState.update { it.copy(showCancelConfirm = true) }
            }
            SubscriptionUiAction.DismissCancel -> _uiState.update { it.copy(showCancelConfirm = false) }
            SubscriptionUiAction.ConfirmCancel -> {
                _uiState.update { it.copy(showCancelConfirm = false) }
                change { cancelSubscription() }
            }
            SubscriptionUiAction.Resume -> change { resumeSubscription() }
            is SubscriptionUiAction.ChangePlan -> change { changePlan(action.planId) }
            SubscriptionUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    private fun onResumed() {
        payments.onResumed()
        load()
        deadline?.cancel()
        deadline = followPlanDeadline().launchIn(viewModelScope)
    }

    /** No purchase while the plan is being changed. */
    private fun onPaymentAction(action: PaymentUiAction) {
        val buys = action is PaymentUiAction.Buy || action == PaymentUiAction.RetryPurchase
        if (!buys || !_uiState.value.isWorking) payments.onAction(action)
    }

    private fun load() {
        loading?.cancel()
        loadError = null
        showContent()
        loading = viewModelScope.launch {
            val onSale = getPlans()
            val refreshed = refreshSubscription()
            if (onSale is AppResult.Success) plans = onSale.value
            // A failure only shows while there is nothing to draw.
            loadError = (onSale as? AppResult.Failure)?.error ?: (refreshed as? AppResult.Failure)?.error
            showContent()
        }
    }

    private fun showContent() {
        val onSale = plans
        val plan = current
        val error = loadError
        val content = when {
            onSale != null && plan != null ->
                SubscriptionContent.Loaded(plan.subscription, onSale.plans, onSale.benefits)
            error != null -> SubscriptionContent.Error(error)
            else -> SubscriptionContent.Loading
        }
        _uiState.update { it.copy(content = content) }
    }

    private fun change(operation: suspend () -> AppResult<Unit>) {
        if (_uiState.value.isWorking) return
        _uiState.update { it.copy(isWorking = true, message = null) }
        viewModelScope.launch {
            val result = operation()
            // The flag just went off: the app leaves the screen by itself.
            val error = (result as? AppResult.Failure)?.error
                ?.takeUnless { it is AppError.Server && it.errorCode == "feature_disabled" }
            _uiState.update { it.copy(isWorking = false, message = error?.toUiMessage()) }
        }
    }
}
