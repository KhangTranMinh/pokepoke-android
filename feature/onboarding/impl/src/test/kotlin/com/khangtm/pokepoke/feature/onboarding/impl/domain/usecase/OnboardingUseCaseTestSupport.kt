package com.khangtm.pokepoke.feature.onboarding.impl.domain.usecase

import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.onboarding.impl.data.repository.OnboardingRepositoryImpl

abstract class OnboardingUseCaseTestBase {

    internal val factory = FakeKeyValueStoreFactory()
    internal val store = factory.create(OnboardingRepositoryImpl.STORE_NAME)
    internal val repository = OnboardingRepositoryImpl(factory)
    internal val isCompleted = IsOnboardingCompletedUseCaseImpl(repository)
    internal val complete = CompleteOnboardingUseCaseImpl(repository)
}
