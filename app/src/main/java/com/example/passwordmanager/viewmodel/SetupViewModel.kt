package com.example.passwordmanager.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SetupState(
    val biometricEnabled: Boolean = false,
    val masterPassword: String = "",
    val confirmMasterPassword: String = ""
)

class SetupViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SetupState())
    val uiState: StateFlow<SetupState> = _uiState.asStateFlow()

    fun toggleBiometric(enabled: Boolean) {
        _uiState.update { it.copy(biometricEnabled = enabled) }
    }

    fun updateMasterPassword(password: String) {
        _uiState.update { it.copy(masterPassword = password) }
    }

    fun updateConfirmMasterPassword(password: String) {
        _uiState.update { it.copy(confirmMasterPassword = password) }
    }

    fun isValidPassword(): Boolean {
        val state = uiState.value
        return state.masterPassword.length >= 12 &&
                state.masterPassword == state.confirmMasterPassword &&
                state.masterPassword.any { it.isDigit() } &&
                state.masterPassword.any { it.isLetter() } &&
                state.masterPassword.any { !it.isLetterOrDigit() }
    }
}
