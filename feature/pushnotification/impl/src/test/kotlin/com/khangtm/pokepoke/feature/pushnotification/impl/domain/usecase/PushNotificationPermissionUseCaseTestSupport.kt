package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.pushnotification.impl.data.repository.PushNotificationPermissionRepositoryImpl

abstract class PushNotificationPermissionUseCaseTestBase {

    internal val factory = FakeKeyValueStoreFactory()
    internal val store = factory.create(PushNotificationPermissionRepositoryImpl.STORE_NAME)
    internal val repository = PushNotificationPermissionRepositoryImpl(factory)
    internal val shouldRequest = ShouldRequestNotificationPermissionUseCaseImpl(repository)
    internal val markAsked = MarkNotificationPermissionAskedUseCaseImpl(repository)
}
