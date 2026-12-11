package com.gk.apps.passwordmanager.ui.biometriclogin

import app.cash.turbine.test
import com.gk.apps.passwordmanager.crypto.WrappedKeyEnvelope
import com.gk.apps.passwordmanager.data.vault.SyntheticVaultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BiometricLoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var vaultRepository: SyntheticVaultRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val dummyEnvelope = WrappedKeyEnvelope(
            wrappedKey = ByteArray(32),
            salt = ByteArray(32),
            iterations = 600_000,
            iv = ByteArray(12)
        )
        vaultRepository = SyntheticVaultRepository(
            initialInitialized = true,
            initialWrappedVek = dummyEnvelope,
            initialBiometricWrappedVek = dummyEnvelope
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialization emits TriggerBiometricPrompt side effect`() = runTest {
        val viewModel = BiometricLoginViewModel(vaultRepository)

        viewModel.sideEffect.test {
            assertEquals(BiometricLoginSideEffect.TriggerBiometricPrompt, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnBiometricSuccess unlocks vault and emits NavigateToVaultDashboard`() = runTest {
        val viewModel = BiometricLoginViewModel(vaultRepository)

        viewModel.sideEffect.test {
            assertEquals(BiometricLoginSideEffect.TriggerBiometricPrompt, awaitItem())

            viewModel.onEvent(BiometricLoginEvent.OnBiometricSuccess)
            testScheduler.advanceUntilIdle()

            assertEquals(BiometricLoginSideEffect.NavigateToVaultDashboard, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnBiometricFailed emits NavigateToMasterPasswordLogin`() = runTest {
        val viewModel = BiometricLoginViewModel(vaultRepository)

        viewModel.sideEffect.test {
            assertEquals(BiometricLoginSideEffect.TriggerBiometricPrompt, awaitItem())

            viewModel.onEvent(BiometricLoginEvent.OnBiometricFailed)
            testScheduler.advanceUntilIdle()

            assertEquals(BiometricLoginSideEffect.NavigateToMasterPasswordLogin, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnUseMasterPasswordClicked emits NavigateToMasterPasswordLogin`() = runTest {
        val viewModel = BiometricLoginViewModel(vaultRepository)

        viewModel.sideEffect.test {
            assertEquals(BiometricLoginSideEffect.TriggerBiometricPrompt, awaitItem())

            viewModel.onEvent(BiometricLoginEvent.OnUseMasterPasswordClicked)
            testScheduler.advanceUntilIdle()

            assertEquals(BiometricLoginSideEffect.NavigateToMasterPasswordLogin, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
