package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.PreparedInAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.LoadInAppMessagesUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.ObserveInAppMessagePendingUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.OpenInAppMessageLinkUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.PrepareInAppMessageUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.RecordInAppMessageActionUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.SyncInAppMessageActionsUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.userId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The in-app messages of the signed-in user, for as long as the activity lives. They are asked when the app comes to the
 * front, after a sign-in and when the server says one is waiting; at most one is shown per app open, and only on a
 * screen that may be interrupted, with nothing else over it.
 */
@HiltViewModel
internal class InAppMessageViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observePending: ObserveInAppMessagePendingUseCase,
    private val syncActions: SyncInAppMessageActionsUseCase,
    private val loadMessages: LoadInAppMessagesUseCase,
    private val prepareMessage: PrepareInAppMessageUseCase,
    private val recordAction: RecordInAppMessageActionUseCase,
    private val openLink: OpenInAppMessageLinkUseCase,
    navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InAppMessageUiState())
    val uiState: StateFlow<InAppMessageUiState> = _uiState.asStateFlow()

    private var userId: String? = null
    private var isEnabled = false
    private var isForeground = false
    private var isWindowFocused = false
    private var isScreenAllowed = false
    private var hasShownThisOpen = false
    private var waiting: List<InAppMessage> = emptyList()

    private var loadJob: Job? = null
    private var presentJob: Job? = null

    /** Runs for a while after each load: a message announced meanwhile is asked for when it ends. */
    private var cooldownJob: Job? = null
    private var isAnnounced = false

    init {
        viewModelScope.launch {
            combine(
                observeAuthState().map { it.userId() },
                observeFeatureEnabled(AppFeature.IN_APP_MESSAGE).map { (it as? AppResult.Success)?.value == true },
            ) { user, enabled -> user to enabled }
                .distinctUntilChanged()
                .collect { (user, enabled) -> onAccount(user, enabled) }
        }
        viewModelScope.launch {
            snapshotFlow { navigator.backStack.lastOrNull() }.collect { key ->
                isScreenAllowed = key != null && key !is NoInterruption
                // Gone to a screen that may not be interrupted (a deeplink): the message has been counted as shown.
                if (key is NoInterruption) _uiState.update { it.copy(message = null) }
                present()
            }
        }
        viewModelScope.launch {
            observePending()
                .mapNotNull { (it as? AppResult.Success)?.value }
                .distinctUntilChanged()
                .drop(1)
                .collect { onAnnounced() }
        }
    }

    fun onAction(action: InAppMessageUiAction) {
        when (action) {
            InAppMessageUiAction.Foreground -> if (!isForeground) {
                isForeground = true
                refresh()
                present()
            }
            InAppMessageUiAction.Background -> {
                isForeground = false
                hasShownThisOpen = false
            }
            is InAppMessageUiAction.WindowFocus -> {
                isWindowFocused = action.isFocused
                present()
            }
            InAppMessageUiAction.Clicked -> close(InAppMessageAction.CLICKED)?.link?.let(openLink::invoke)
            InAppMessageUiAction.Dismissed -> close(InAppMessageAction.DISMISSED)
        }
    }

    private fun onAccount(user: String?, enabled: Boolean) {
        if (user != userId || !enabled) forget()
        userId = user
        isEnabled = enabled
        loadJob?.cancel()
        if (isForeground) refresh()
    }

    /** Everything that belonged to the user before, or that may not be shown any more. */
    private fun forget() {
        presentJob?.cancel()
        cooldownJob?.cancel()
        cooldownJob = null
        isAnnounced = false
        waiting = emptyList()
        _uiState.update { it.copy(message = null) }
    }

    private fun onAnnounced() {
        if (userId == null || !isEnabled || hasShownThisOpen) return
        if (cooldownJob?.isActive == true) isAnnounced = true else refresh()
    }

    private fun refresh() {
        if (userId == null || loadJob?.isActive == true) return
        if (!isEnabled) {
            loadJob = viewModelScope.launch { syncActions() }
            return
        }
        isAnnounced = false
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            delay(ANNOUNCE_INTERVAL_MILLIS)
            cooldownJob = null
            if (isAnnounced) {
                isAnnounced = false
                onAnnounced()
            }
        }
        loadJob = viewModelScope.launch {
            // A failure keeps what was waiting; the next trigger asks again.
            val messages = (loadMessages() as? AppResult.Success)?.value ?: return@launch
            waiting = messages
            present()
        }
    }

    private fun canPresent() = isEnabled && isForeground && isWindowFocused && isScreenAllowed &&
        !hasShownThisOpen && _uiState.value.message == null && waiting.isNotEmpty()

    private fun present() {
        if (presentJob?.isActive == true || !canPresent()) return
        presentJob = viewModelScope.launch {
            while (canPresent()) {
                val next = waiting.first()
                val prepared = (prepareMessage(next) as? AppResult.Success)?.value
                // Loading the image takes a while: look again.
                if (!canPresent() || waiting.first().id != next.id) continue
                if (prepared == null) waiting = waiting.drop(1) else show(prepared)
            }
        }
    }

    private fun show(prepared: PreparedInAppMessage) {
        hasShownThisOpen = true
        waiting = emptyList()
        _uiState.update { it.copy(message = prepared) }
        record(prepared.message.id, InAppMessageAction.SHOWN)
    }

    private fun close(action: InAppMessageAction): InAppMessage? {
        val message = _uiState.value.message?.message ?: return null
        _uiState.update { it.copy(message = null) }
        record(message.id, action)
        return message
    }

    private fun record(messageId: String, action: InAppMessageAction) {
        val user = userId ?: return
        viewModelScope.launch { recordAction(user, messageId, action) }
    }

    private companion object {
        /** `X-InApp-Pending` comes on many responses: at most one load in this time. */
        const val ANNOUNCE_INTERVAL_MILLIS = 10_000L
    }
}
