package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage
import com.khangtm.pokepoke.ui.common.UiMessage

/** The credit row; [balance] is `null` until one is saved. */
internal data class CreditRow(val balance: CreditBalance?)

/** What the Shop row leads to, by the `topup` and `subscription` flags. */
internal enum class ShopEntry { CREDITS, SUBSCRIPTION, ALL }

/** The row "Avatar", and what the header draws; both values null until a copy is saved. */
internal data class AppearanceRow(val avatarImageUrl: String? = null, val frameId: String? = null)

/** The promotional messages switch; [enabled] is null, and the switch off limits, while the value is not known. */
internal data class PromotionsRow(val enabled: Boolean? = null, val isSaving: Boolean = false)

internal data class ProfileUiState(
    /** `null` while the sign-in state is loading. */
    val auth: AuthState? = null,
    /** `null` = no row: signed out, or the `credit_balance` flag is off. */
    val credit: CreditRow? = null,
    /** `null` = no row: signed out, or both flags of the Shop off. */
    val shop: ShopEntry? = null,
    /** `null` = no row and the initial only: signed out, or the `appearance` flag is off. */
    val appearance: AppearanceRow? = null,
    /** `null` = no row: signed out, or the `inapp` flag is off. */
    val promotions: PromotionsRow? = null,
    /** The "share usage data" switch; shown signed in or not. */
    val shareUsage: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM,
    /** For example `1.0.0 (1)`; empty when unknown. */
    val appVersion: String = "",
    val showLanguagePicker: Boolean = false,
    val showLogoutConfirm: Boolean = false,
    val message: UiMessage? = null,
)
