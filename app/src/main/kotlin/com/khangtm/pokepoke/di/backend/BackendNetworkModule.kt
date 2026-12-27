package com.khangtm.pokepoke.di.backend

import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.network.BackendErrorCodeParser
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Bindings for talking to the Pokepoke backend that every feature shares. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class BackendNetworkModule {

    /** The backend's error format; every repository reads error codes with it through [HttpErrorCodeParser]. */
    @Binds
    abstract fun bindHttpErrorCodeParser(impl: BackendErrorCodeParser): HttpErrorCodeParser
}
