package com.gk.apps.passwordmanager.ui.biometricsetup

import app.cash.turbine.test
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareStatus
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricPreferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BiometricSetupViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var hardwareHelper: SyntheticBiometricHardwareHelper
    private lateinit var preferenceRepository: SyntheticBiometricPreferenceRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        hardwareHelper = SyntheticBiometricHardwareHelper(BiometricHardwareStatus.AVAILABLE)
        preferenceRepository = SyntheticBiometricPreferenceRepository(initialEnabled = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialization sets state from available hardware helper`() = runTest {
        val viewModel = BiometricSetupViewModel(hardwareHelper, preferenceRepository)
        testScheduler.advanceUntilIdle()

        assertEquals(BiometricHardwareStatus.AVAILABLE, viewModel.uiState.value.biometricStatus)
        assertTrue(viewModel.uiState.value.isBiometricEnabled)
        assertTrue(preferenceRepository.isBiometricEnabled.value)
    }

    @Test
    fun `initialization sets state from unsupported hardware helper`() = runTest {
        hardwareHelper.setStatus(BiometricHardwareStatus.UNSUPPORTED)
        val viewModel = BiometricSetupViewModel(hardwareHelper, preferenceRepository)
        testScheduler.advanceUntilIdle()

        assertEquals(BiometricHardwareStatus.UNSUPPORTED, viewModel.uiState.value.biometricStatus)
        assertFalse(viewModel.uiState.value.isBiometricEnabled)
        assertFalse(preferenceRepository.isBiometricEnabled.value)
    }

    @Test
    fun `OnToggleBiometric updates uiState and repository`() = runTest {
        val viewModel = BiometricSetupViewModel(hardwareHelper, preferenceRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(BiometricSetupEvent.OnToggleBiometric(false))

        assertFalse(viewModel.uiState.value.isBiometricEnabled)
        assertFalse(preferenceRepository.isBiometricEnabled.value)

        viewModel.onEvent(BiometricSetupEvent.OnToggleBiometric(true))

        assertTrue(viewModel.uiState.value.isBiometricEnabled)
        assertTrue(preferenceRepository.isBiometricEnabled.value)
    }

    @Test
    fun `OnContinueClicked emits NavigateToMasterPasswordSetup side effect`() = runTest {
        val viewModel = BiometricSetupViewModel(hardwareHelper, preferenceRepository)
        testScheduler.advanceUntilIdle()

        viewModel.sideEffect.test {
            viewModel.onEvent(BiometricSetupEvent.OnContinueClicked)
            val effect = awaitItem()
            assertTrue(effect is BiometricSetupSideEffect.NavigateToMasterPasswordSetup)
            assertTrue((effect as BiometricSetupSideEffect.NavigateToMasterPasswordSetup).isBiometricEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnBackClicked emits NavigateBack side effect`() = runTest {
        val viewModel = BiometricSetupViewModel(hardwareHelper, preferenceRepository)
        testScheduler.advanceUntilIdle()

        viewModel.sideEffect.test {
            viewModel.onEvent(BiometricSetupEvent.OnBackClicked)
            assertEquals(BiometricSetupSideEffect.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
