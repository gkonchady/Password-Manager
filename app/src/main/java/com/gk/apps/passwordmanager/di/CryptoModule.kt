package com.gk.apps.passwordmanager.di

import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.NativeCryptoManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CryptoModule {

    @Provides
    @Singleton
    fun provideCryptoManager(
        @DefaultDispatcher dispatcher: CoroutineDispatcher
    ): CryptoManager = NativeCryptoManager(dispatcher = dispatcher)
}
