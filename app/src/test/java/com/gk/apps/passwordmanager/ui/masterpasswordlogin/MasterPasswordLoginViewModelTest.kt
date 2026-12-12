package com.gk.apps.passwordmanager.ui.masterpasswordlogin

import app.cash.turbine.test
import com.gk.apps.passwordmanager.crypto.CryptoPolicy
import com.gk.apps.passwordmanager.crypto.NativeCryptoManager
import com.gk.apps.passwordmanager.data.vault.SyntheticVaultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MasterPasswordLoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var cryptoManager: NativeCryptoManager
    private lateinit var vaultRepository: SyntheticVaultRepository
    private val correctPassword = "ValidMasterPassword123!"

    @Before
    fun setUp() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        cryptoManager = NativeCryptoManager(dispatcher = testDispatcher)
        vaultRepository = SyntheticVaultRepository()

        val salt = cryptoManager.generateSalt()
        val kek = cryptoManager.deriveKek(correctPassword.toCharArray(), salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val vek = cryptoManager.generateVek()
        val wrappedVek = cryptoManager.wrapKey(vek, kek, salt, CryptoPolicy.DEFAULT_ITERATIONS)

        vaultRepository.saveVaultSetup(wrappedVek = wrappedVek)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState has biometric failed description`() = runTest {
        val viewModel = MasterPasswordLoginViewModel(cryptoManager, vaultRepository, isBiometricFailed = true)
        assertTrue(viewModel.uiState.value.isBiometricFailedReason)
    }

    @Test
    fun `OnPasswordChanged updates uiState password`() = runTest {
        val viewModel = MasterPasswordLoginViewModel(cryptoManager, vaultRepository)
        viewModel.onEvent(MasterPasswordLoginEvent.OnPasswordChanged("Password123"))

        assertEquals("Password123", viewModel.uiState.value.password)
    }

    @Test
    fun `OnUnlockClicked with correct password emits NavigateToVaultDashboard`() = runTest {
        val viewModel = MasterPasswordLoginViewModel(cryptoManager, vaultRepository)
        viewModel.onEvent(MasterPasswordLoginEvent.OnPasswordChanged(correctPassword))

        viewModel.sideEffect.test {
            viewModel.onEvent(MasterPasswordLoginEvent.OnUnlockClicked)
            testScheduler.advanceUntilIdle()

            assertEquals(MasterPasswordLoginSideEffect.NavigateToVaultDashboard, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnUnlockClicked with wrong password sets error message`() = runTest {
        val viewModel = MasterPasswordLoginViewModel(cryptoManager, vaultRepository)
        viewModel.onEvent(MasterPasswordLoginEvent.OnPasswordChanged("WrongPassword123!"))

        viewModel.sideEffect.test {
            viewModel.onEvent(MasterPasswordLoginEvent.OnUnlockClicked)
            testScheduler.advanceUntilIdle()

            val effect = awaitItem()
            assertTrue(effect is MasterPasswordLoginSideEffect.ShowError)
            assertNotNull(viewModel.uiState.value.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
