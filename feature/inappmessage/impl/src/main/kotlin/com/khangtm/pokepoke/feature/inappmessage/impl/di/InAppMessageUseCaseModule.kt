package com.khangtm.pokepoke.feature.inappmessage.impl.di

import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.LoadInAppMessagesUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.LoadInAppMessagesUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.ObserveInAppMessagePendingUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.ObserveInAppMessagePendingUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.OpenInAppMessageLinkUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.OpenInAppMessageLinkUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.PrepareInAppMessageUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.PrepareInAppMessageUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.RecordInAppMessageActionUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.RecordInAppMessageActionUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.SyncInAppMessageActionsUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.SyncInAppMessageActionsUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

/** In the ViewModel component: opening a link needs the dispatcher of the activity. */
@Module
@InstallIn(ViewModelComponent::class)
internal abstract class InAppMessageUseCaseModule {

    @Binds
    abstract fun bindObserveInAppMessagePending(impl: ObserveInAppMessagePendingUseCaseImpl): ObserveInAppMessagePendingUseCase

    @Binds
    abstract fun bindSyncInAppMessageActions(impl: SyncInAppMessageActionsUseCaseImpl): SyncInAppMessageActionsUseCase

    @Binds
    abstract fun bindLoadInAppMessages(impl: LoadInAppMessagesUseCaseImpl): LoadInAppMessagesUseCase

    @Binds
    abstract fun bindPrepareInAppMessage(impl: PrepareInAppMessageUseCaseImpl): PrepareInAppMessageUseCase

    @Binds
    abstract fun bindRecordInAppMessageAction(impl: RecordInAppMessageActionUseCaseImpl): RecordInAppMessageActionUseCase

    @Binds
    abstract fun bindOpenInAppMessageLink(impl: OpenInAppMessageLinkUseCaseImpl): OpenInAppMessageLinkUseCase
}
