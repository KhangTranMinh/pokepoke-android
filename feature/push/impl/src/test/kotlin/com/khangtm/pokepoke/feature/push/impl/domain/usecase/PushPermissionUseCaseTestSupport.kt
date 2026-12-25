package com.khangtm.pokepoke.feature.push.impl.domain.usecase

import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.push.impl.data.repository.PushPermissionRepositoryImpl

abstract class PushPermissionUseCaseTestBase {

    internal val factory = FakeKeyValueStoreFactory()
    internal val store = factory.create(PushPermissionRepositoryImpl.STORE_NAME)
    internal val repository = PushPermissionRepositoryImpl(factory)
    internal val shouldRequest = ShouldRequestNotificationPermissionUseCaseImpl(repository)
    internal val markAsked = MarkNotificationPermissionAskedUseCaseImpl(repository)
}
