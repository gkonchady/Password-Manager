package com.gk.apps.passwordmanager.ui.masterpasswordlogin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.crypto.CryptoManager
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
import java.util.Arrays
import javax.inject.Inject

@HiltViewModel
class MasterPasswordLoginViewModel @Inject constructor(
    private val cryptoManager: CryptoManager,
    private val vaultRepository: VaultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MasterPasswordLoginUiState(isBiometricFailedReason = true)
    )
    val uiState: StateFlow<MasterPasswordLoginUiState> = _uiState.asStateFlow()

    private val _sideEffect = Channel<MasterPasswordLoginSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<MasterPasswordLoginSideEffect> = _sideEffect.receiveAsFlow()

    fun onEvent(event: MasterPasswordLoginEvent) {
        when (event) {
            is MasterPasswordLoginEvent.OnPasswordChanged -> {
                _uiState.update { it.copy(password = event.password, errorMessage = null) }
            }
            MasterPasswordLoginEvent.OnTogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            MasterPasswordLoginEvent.OnUnlockClicked -> {
                unlockVault()
            }
        }
    }

    private fun unlockVault() {
        val currentState = _uiState.value
        if (currentState.password.isEmpty() || currentState.isLoading) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val passwordChars = currentState.password.toCharArray()
            val result = vaultRepository.unlockWithMasterPassword(passwordChars, cryptoManager)
            Arrays.fill(passwordChars, ' ')

            _uiState.update { it.copy(isLoading = false) }

            if (result.isSuccess) {
                _sideEffect.send(MasterPasswordLoginSideEffect.NavigateToVaultDashboard)
            } else {
                val error = "Incorrect master password."
                _uiState.update { it.copy(errorMessage = error) }
                _sideEffect.send(MasterPasswordLoginSideEffect.ShowError(error))
            }
        }
    }
}
