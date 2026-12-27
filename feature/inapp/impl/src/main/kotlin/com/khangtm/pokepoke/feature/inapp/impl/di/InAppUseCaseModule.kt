package com.khangtm.pokepoke.feature.inapp.impl.di

import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.LoadInAppMessagesUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.LoadInAppMessagesUseCaseImpl
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.ObserveInAppPendingUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.ObserveInAppPendingUseCaseImpl
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.OpenInAppLinkUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.OpenInAppLinkUseCaseImpl
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.PrepareInAppMessageUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.PrepareInAppMessageUseCaseImpl
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.RecordInAppActionUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.RecordInAppActionUseCaseImpl
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.SyncInAppActionsUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.usecase.SyncInAppActionsUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

/** In the ViewModel component: opening a link needs the dispatcher of the activity. */
@Module
@InstallIn(ViewModelComponent::class)
internal abstract class InAppUseCaseModule {

    @Binds
    abstract fun bindObserveInAppPending(impl: ObserveInAppPendingUseCaseImpl): ObserveInAppPendingUseCase

    @Binds
    abstract fun bindSyncInAppActions(impl: SyncInAppActionsUseCaseImpl): SyncInAppActionsUseCase

    @Binds
    abstract fun bindLoadInAppMessages(impl: LoadInAppMessagesUseCaseImpl): LoadInAppMessagesUseCase

    @Binds
    abstract fun bindPrepareInAppMessage(impl: PrepareInAppMessageUseCaseImpl): PrepareInAppMessageUseCase

    @Binds
    abstract fun bindRecordInAppAction(impl: RecordInAppActionUseCaseImpl): RecordInAppActionUseCase

    @Binds
    abstract fun bindOpenInAppLink(impl: OpenInAppLinkUseCaseImpl): OpenInAppLinkUseCase
}
