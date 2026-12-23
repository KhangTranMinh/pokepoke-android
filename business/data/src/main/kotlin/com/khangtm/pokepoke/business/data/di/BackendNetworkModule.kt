package com.khangtm.pokepoke.business.data.di

import com.khangtm.pokepoke.business.data.network.BackendErrorCodeParser
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Bindings for talking to the Pokepoke backend that are not specific to one kind of data. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class BackendNetworkModule {

    /** The backend's error format; every repository (of `:business:data` and of the features) reads error codes with it. */
    @Binds
    abstract fun bindHttpErrorCodeParser(impl: BackendErrorCodeParser): HttpErrorCodeParser
}
