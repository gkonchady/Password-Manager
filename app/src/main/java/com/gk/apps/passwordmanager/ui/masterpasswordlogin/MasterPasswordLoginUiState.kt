package com.gk.apps.passwordmanager.ui.masterpasswordlogin

data class MasterPasswordLoginUiState(
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isBiometricFailedReason: Boolean = true,
    val errorMessage: String? = null
)
