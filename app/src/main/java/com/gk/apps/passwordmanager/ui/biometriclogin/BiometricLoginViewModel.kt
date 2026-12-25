package com.gk.apps.passwordmanager.ui.biometriclogin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.data.vault.VaultRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BiometricLoginViewModel @Inject constructor(
    private val vaultRepository: VaultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BiometricLoginUiState())
    val uiState: StateFlow<BiometricLoginUiState> = _uiState.asStateFlow()

    private val _sideEffect = Channel<BiometricLoginSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<BiometricLoginSideEffect> = _sideEffect.receiveAsFlow()

    init {
        requestBiometricPrompt()
    }

    fun onEvent(event: BiometricLoginEvent) {
        when (event) {
            BiometricLoginEvent.OnBiometricPromptRequested -> requestBiometricPrompt()
            BiometricLoginEvent.OnBiometricSuccess -> handleBiometricSuccess()
            BiometricLoginEvent.OnBiometricFailed -> handleBiometricFailed()
            BiometricLoginEvent.OnUseMasterPasswordClicked -> handleUseMasterPasswordClicked()
        }
    }

    private fun requestBiometricPrompt() {
        viewModelScope.launch {
            _sideEffect.send(BiometricLoginSideEffect.TriggerBiometricPrompt)
        }
    }

    private fun handleBiometricSuccess() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = vaultRepository.unlockWithBiometric()
            _uiState.update { it.copy(isLoading = false) }
            if (result.isSuccess) {
                _sideEffect.send(BiometricLoginSideEffect.NavigateToVaultDashboard)
            } else {
                _sideEffect.send(BiometricLoginSideEffect.NavigateToMasterPasswordLogin)
            }
        }
    }

    private fun handleBiometricFailed() {
        viewModelScope.launch {
            _sideEffect.send(BiometricLoginSideEffect.NavigateToMasterPasswordLogin)
        }
    }

    private fun handleUseMasterPasswordClicked() {
        viewModelScope.launch {
            _sideEffect.send(BiometricLoginSideEffect.NavigateToMasterPasswordLogin)
        }
    }
}
