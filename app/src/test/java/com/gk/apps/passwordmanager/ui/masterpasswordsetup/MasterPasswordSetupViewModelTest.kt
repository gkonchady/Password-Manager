package com.gk.apps.passwordmanager.ui.masterpasswordsetup

import app.cash.turbine.test
import com.gk.apps.passwordmanager.crypto.NativeCryptoManager
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.onboarding.SyntheticOnboardingRepository
import com.gk.apps.passwordmanager.data.vault.SyntheticVaultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MasterPasswordSetupViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var cryptoManager: NativeCryptoManager
    private lateinit var biometricPreferenceRepository: SyntheticBiometricPreferenceRepository
    private lateinit var onboardingRepository: SyntheticOnboardingRepository
    private lateinit var vaultRepository: SyntheticVaultRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        cryptoManager = NativeCryptoManager(dispatcher = testDispatcher)
        biometricPreferenceRepository = SyntheticBiometricPreferenceRepository(initialEnabled = true)
        onboardingRepository = SyntheticOnboardingRepository(initialCompleted = false)
        vaultRepository = SyntheticVaultRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState has empty fields and isValid is false`() = runTest {
        val viewModel = MasterPasswordSetupViewModel(
            cryptoManager, biometricPreferenceRepository, onboardingRepository, vaultRepository
        )
        assertFalse(viewModel.uiState.value.isValid)
        assertFalse(viewModel.uiState.value.isMinLengthSatisfied)
        assertFalse(viewModel.uiState.value.doPasswordsMatch)
    }

    @Test
    fun `password under 12 characters keeps isValid false`() = runTest {
        val viewModel = MasterPasswordSetupViewModel(
            cryptoManager, biometricPreferenceRepository, onboardingRepository, vaultRepository
        )
        viewModel.onEvent(MasterPasswordSetupEvent.OnPasswordChanged("Short123!"))
        viewModel.onEvent(MasterPasswordSetupEvent.OnConfirmPasswordChanged("Short123!"))

        assertFalse(viewModel.uiState.value.isValid)
        assertFalse(viewModel.uiState.value.isMinLengthSatisfied)
        assertTrue(viewModel.uiState.value.doPasswordsMatch)
    }

    @Test
    fun `mismatched passwords keeps isValid false`() = runTest {
        val viewModel = MasterPasswordSetupViewModel(
            cryptoManager, biometricPreferenceRepository, onboardingRepository, vaultRepository
        )
        viewModel.onEvent(MasterPasswordSetupEvent.OnPasswordChanged("LongPassword123!"))
        viewModel.onEvent(MasterPasswordSetupEvent.OnConfirmPasswordChanged("LongPassword456!"))

        assertFalse(viewModel.uiState.value.isValid)
        assertTrue(viewModel.uiState.value.isMinLengthSatisfied)
        assertFalse(viewModel.uiState.value.doPasswordsMatch)
    }

    @Test
    fun `matching password with 12 plus characters sets isValid true`() = runTest {
        val viewModel = MasterPasswordSetupViewModel(
            cryptoManager, biometricPreferenceRepository, onboardingRepository, vaultRepository
        )
        viewModel.onEvent(MasterPasswordSetupEvent.OnPasswordChanged("ValidPassword123!"))
        viewModel.onEvent(MasterPasswordSetupEvent.OnConfirmPasswordChanged("ValidPassword123!"))

        assertTrue(viewModel.uiState.value.isValid)
        assertTrue(viewModel.uiState.value.isMinLengthSatisfied)
        assertTrue(viewModel.uiState.value.doPasswordsMatch)
    }

    @Test
    fun `OnFinishSetupClicked initializes keys, completes onboarding and navigates to dashboard`() = runTest {
        val viewModel = MasterPasswordSetupViewModel(
            cryptoManager, biometricPreferenceRepository, onboardingRepository, vaultRepository
        )

        viewModel.onEvent(MasterPasswordSetupEvent.OnPasswordChanged("StrongMasterPassword123!"))
        viewModel.onEvent(MasterPasswordSetupEvent.OnConfirmPasswordChanged("StrongMasterPassword123!"))

        viewModel.sideEffect.test {
            viewModel.onEvent(MasterPasswordSetupEvent.OnFinishSetupClicked)
            testScheduler.advanceUntilIdle()

            assertEquals(MasterPasswordSetupSideEffect.NavigateToVaultDashboard, awaitItem())
            assertTrue(onboardingRepository.isOnboardingCompleted.value)
            assertTrue(vaultRepository.isVaultInitialized.value)
            assertNotNull(vaultRepository.wrappedVek.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnBackClicked emits NavigateBack side effect`() = runTest {
        val viewModel = MasterPasswordSetupViewModel(
            cryptoManager, biometricPreferenceRepository, onboardingRepository, vaultRepository
        )

        viewModel.sideEffect.test {
            viewModel.onEvent(MasterPasswordSetupEvent.OnBackClicked)
            assertEquals(MasterPasswordSetupSideEffect.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
