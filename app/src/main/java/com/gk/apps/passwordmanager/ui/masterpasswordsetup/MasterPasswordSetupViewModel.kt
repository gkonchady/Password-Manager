package com.gk.apps.passwordmanager.ui.masterpasswordsetup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.CryptoPolicy
import com.gk.apps.passwordmanager.data.biometric.BiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepository
import com.gk.apps.passwordmanager.data.vault.VaultRepository
import com.gk.apps.passwordmanager.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Arrays
import javax.inject.Inject

@HiltViewModel
class MasterPasswordSetupViewModel @Inject constructor(
    private val cryptoManager: CryptoManager,
    private val biometricPreferenceRepository: BiometricPreferenceRepository,
    private val onboardingRepository: OnboardingRepository,
    private val vaultRepository: VaultRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MasterPasswordSetupUiState())
    val uiState: StateFlow<MasterPasswordSetupUiState> = _uiState.asStateFlow()

    private val _sideEffect = Channel<MasterPasswordSetupSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<MasterPasswordSetupSideEffect> = _sideEffect.receiveAsFlow()

    fun onEvent(event: MasterPasswordSetupEvent) {
        when (event) {
            is MasterPasswordSetupEvent.OnPasswordChanged -> {
                _uiState.update { it.copy(password = event.password, errorMessage = null) }
            }
            is MasterPasswordSetupEvent.OnConfirmPasswordChanged -> {
                _uiState.update { it.copy(confirmPassword = event.confirmPassword, errorMessage = null) }
            }
            MasterPasswordSetupEvent.OnTogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            MasterPasswordSetupEvent.OnToggleConfirmPasswordVisibility -> {
                _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
            }
            MasterPasswordSetupEvent.OnBackClicked -> {
                viewModelScope.launch {
                    _sideEffect.send(MasterPasswordSetupSideEffect.NavigateBack)
                }
            }
            MasterPasswordSetupEvent.OnFinishSetupClicked -> {
                finishSetup()
            }
        }
    }

    private fun finishSetup() {
        val currentState = _uiState.value
        if (!currentState.isValid || currentState.isLoading) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val passwordChars = currentState.password.toCharArray()
            try {
                val salt = cryptoManager.generateSalt()
                val kek = cryptoManager.deriveKek(
                    password = passwordChars,
                    salt = salt,
                    iterations = CryptoPolicy.DEFAULT_ITERATIONS
                )

                val vek = cryptoManager.generateVek()
                val wrappedVek = cryptoManager.wrapKey(
                    keyToWrap = vek,
                    kek = kek,
                    salt = salt,
                    iterations = CryptoPolicy.DEFAULT_ITERATIONS
                )

                val useBiometric = biometricPreferenceRepository.isBiometricEnabled.value
                val biometricWrappedVek = if (useBiometric) {
                    val alias = "vault_biometric_key"
                    val created = cryptoManager.createBiometricKey(alias)
                    if (created) {
                        try {
                            cryptoManager.wrapKeyWithBiometric(vek, alias)
                        } catch (_: Exception) {
                            null
                        }
                    } else null
                } else null

                vaultRepository.saveVaultSetup(
                    wrappedVek = wrappedVek,
                    biometricWrappedVek = biometricWrappedVek,
                    vek = vek
                )

                sessionManager.unlockSession(vek)

                Arrays.fill(passwordChars, ' ')
                Arrays.fill(kek, 0.toByte())
                Arrays.fill(vek, 0.toByte())

                onboardingRepository.setOnboardingCompleted(true)
                _uiState.update { it.copy(isLoading = false) }
                _sideEffect.send(MasterPasswordSetupSideEffect.NavigateToVaultDashboard)

            } catch (e: Exception) {
                Arrays.fill(passwordChars, ' ')
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
                _sideEffect.send(MasterPasswordSetupSideEffect.ShowError(e.localizedMessage ?: "Setup failed"))
            }
        }
    }
}
