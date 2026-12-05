package com.gk.apps.passwordmanager.ui.masterpasswordsetup

data class MasterPasswordSetupUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isMinLengthSatisfied: Boolean get() = password.length >= 12
    val doPasswordsMatch: Boolean get() = password.isNotEmpty() && password == confirmPassword
    val isValid: Boolean get() = isMinLengthSatisfied && doPasswordsMatch
}
