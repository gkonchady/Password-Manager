package com.gk.apps.passwordmanager.di

import android.content.Context
import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.data.biometric.AndroidBiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.BiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.credential.CredentialRepository
import com.gk.apps.passwordmanager.data.credential.CredentialRepositoryImpl
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepository
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepositoryImpl
import com.gk.apps.passwordmanager.data.vault.VaultRepositoryImpl
import com.gk.apps.passwordmanager.data.vault.VaultRepository
import com.gk.apps.passwordmanager.session.DefaultSessionManager
import com.gk.apps.passwordmanager.session.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideOnboardingRepository(
        @ApplicationContext context: Context
    ): OnboardingRepository = OnboardingRepositoryImpl(context = context, initialCompleted = false)

    @Provides
    @Singleton
    fun provideBiometricHardwareHelper(
        @ApplicationContext context: Context
    ): BiometricHardwareHelper = AndroidBiometricHardwareHelper(context = context)

    @Provides
    @Singleton
    fun provideBiometricPreferenceRepository(): BiometricPreferenceRepository =
        SyntheticBiometricPreferenceRepository(initialEnabled = true)

    @Provides
    @Singleton
    fun provideSessionManager(): SessionManager = DefaultSessionManager()

    @Provides
    @Singleton
    fun provideVaultRepository(
        @ApplicationContext context: Context,
        sessionManager: SessionManager
    ): VaultRepository = VaultRepositoryImpl(context = context, sessionManager = sessionManager)

    @Provides
    @Singleton
    fun provideCredentialRepository(
        @ApplicationContext context: Context,
        cryptoManager: CryptoManager,
        sessionManager: SessionManager
    ): CredentialRepository = CredentialRepositoryImpl(
        cryptoManager = cryptoManager,
        context = context,
        sessionManager = sessionManager,
        getActiveVek = { sessionManager.activeVek }
    )
}
