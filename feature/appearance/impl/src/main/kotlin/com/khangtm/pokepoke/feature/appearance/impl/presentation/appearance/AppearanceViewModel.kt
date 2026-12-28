package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.SaveOutcome
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ObserveAppearanceDetailsUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.SaveAppearanceUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.payment.api.GetPlanTierUseCase
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.ui.state.toUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class AppearanceViewModel @Inject constructor(
    private val observeDetails: ObserveAppearanceDetailsUseCase,
    private val refreshAppearance: RefreshAppearanceUseCase,
    private val saveAppearance: SaveAppearanceUseCase,
    private val getPlanTier: GetPlanTierUseCase,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppearanceUiState())
    val uiState: StateFlow<AppearanceUiState> = _uiState.asStateFlow()

    private var details: AppearanceDetails? = null

    /** Null = not known: nothing is locked and the server decides. */
    private val tier = MutableStateFlow<PlanTier?>(null)
    private var canSubscribe = false
    private var loadError: AppError? = null
    private var isRefreshing = false

    init {
        viewModelScope.launch {
            combine(observeDetails(), tier, observeFeatureEnabled(AppFeature.SUBSCRIPTION), ::Triple).collect {
                    (saved, plan, subscription) ->
                canSubscribe = (subscription as? AppResult.Success)?.value == true
                when (saved) {
                    is AppResult.Success -> details = saved.value
                    is AppResult.Failure -> loadError = saved.error
                }
                render(plan)
            }
        }
        viewModelScope.launch {
            observeAuthState().collect { result ->
                val session = ((result as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session
                _uiState.update { it.copy(name = session?.displayName.orEmpty()) }
            }
        }
    }

    fun onAction(action: AppearanceUiAction) {
        when (action) {
            AppearanceUiAction.Shown -> refresh()
            AppearanceUiAction.Retry -> {
                loadError = null
                render(tier.value)
                refresh()
            }
            AppearanceUiAction.Back -> navigator.goBack()
            AppearanceUiAction.ChooseAvatar -> if (!_uiState.value.isSaving) _uiState.update { it.copy(isPicking = true) }
            AppearanceUiAction.ClosePicker -> _uiState.update { it.copy(isPicking = false) }
            is AppearanceUiAction.PickAvatar -> pickAvatar(action.pokemonId)
            is AppearanceUiAction.PickFrame -> pick({ it.frames }, action.frameId) { AppearanceChange.Frame(it) }
            is AppearanceUiAction.PickTheme -> pick({ it.themes }, action.themeId) { AppearanceChange.Theme(it) }
            AppearanceUiAction.DismissPlanRequired -> _uiState.update { it.copy(planRequired = null) }
            AppearanceUiAction.SeePlans -> {
                _uiState.update { it.copy(planRequired = null) }
                openPlans()
            }
            AppearanceUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    /** The appearance and the plan: both change outside this screen (another device, a purchase). */
    private fun refresh() {
        if (isRefreshing) return
        isRefreshing = true
        viewModelScope.launch {
            val refreshed = refreshAppearance()
            if (refreshed is AppResult.Failure) {
                loadError = refreshed.error
                _uiState.update { it.copy(message = refreshed.error.toUiMessage()) }
            } else {
                loadError = null
            }
            render(tier.value)
            val plan = getPlanTier()
            tier.value = (plan as? AppResult.Success)?.value
            isRefreshing = false
        }
    }

    private fun pickAvatar(pokemonId: Int?) {
        _uiState.update { it.copy(isPicking = false) }
        val current = details?.appearance ?: return
        if (current.effective.avatarPokemonId != pokemonId) save(AppearanceChange.Avatar(pokemonId))
    }

    private fun pick(
        rows: (AppearanceContent.Ready) -> List<AppearanceChoice>,
        id: String?,
        change: (String?) -> AppearanceChange,
    ) {
        val ready = _uiState.value.content as? AppearanceContent.Ready ?: return
        val choice = rows(ready).firstOrNull { it.id == id } ?: return
        when {
            choice.isCurrent -> Unit
            choice.isLocked -> openPlans()
            else -> save(change(id))
        }
    }

    private fun openPlans() {
        if (canSubscribe) navigator.execute(NavRequest.Push(SubscriptionNavKey))
    }

    private fun save(change: AppearanceChange) {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = saveAppearance(change)) {
                is AppResult.Success -> {
                    val outcome = result.value
                    if (outcome is SaveOutcome.PlanRequired) {
                        _uiState.update { it.copy(planRequired = PlanRequired(outcome.requiredPlan, canSubscribe)) }
                        // The plan this screen locked by was out of date.
                        val plan = getPlanTier()
                        tier.value = (plan as? AppResult.Success)?.value
                    }
                }
                is AppResult.Failure -> _uiState.update { it.copy(message = result.error.toUiMessage()) }
            }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    private fun render(plan: PlanTier?) {
        val saved = details
        val content = if (saved == null) {
            loadError?.let { AppearanceContent.Error(it) } ?: AppearanceContent.Loading
        } else {
            val effective = saved.appearance.effective
            val selected = saved.appearance.selected
            AppearanceContent.Ready(
                avatarImageUrl = saved.appearance.avatarImageUrl,
                frameId = effective.frameId,
                frames = choices(
                    saved.frames.filter { it.id in DRAWN_FRAMES }.map { it.id to it.requiredPlan },
                    effective.frameId,
                    selected.frameId,
                    plan,
                ),
                themes = choices(
                    saved.themes.filter { it.id in DRAWN_THEMES }.map { it.id to it.requiredPlan },
                    effective.themeId,
                    selected.themeId,
                    plan,
                ),
                canSubscribe = canSubscribe,
            )
        }
        _uiState.update { it.copy(content = content) }
    }

    /** "None" and the [known] options. An effective one this version cannot draw looks like none and is marked so. */
    private fun choices(
        known: List<Pair<String, PlanTier?>>,
        effective: String?,
        picked: String?,
        plan: PlanTier?,
    ): List<AppearanceChoice> {
        val current = effective?.takeIf { id -> known.any { it.first == id } }
        val none = AppearanceChoice(null, null, isCurrent = current == null, isWaiting = false, isLocked = false)
        return listOf(none) + known.map { (id, requiredPlan) ->
            val isCurrent = id == current
            AppearanceChoice(
                id = id,
                requiredPlan = requiredPlan,
                isCurrent = isCurrent,
                isWaiting = !isCurrent && id == picked,
                isLocked = !isCurrent && plan != null && requiredPlan != null && plan < requiredPlan,
            )
        }
    }

    internal companion object {
        /** The frames with a ring and a name in this version. */
        private val DRAWN_FRAMES = setOf("basic", "gold")

        /** The themes the design system has colours for (`PokeTypeTheme`; a test keeps the two equal). */
        val DRAWN_THEMES = setOf("fire", "water", "grass", "electric", "psychic", "dragon")
    }
}
