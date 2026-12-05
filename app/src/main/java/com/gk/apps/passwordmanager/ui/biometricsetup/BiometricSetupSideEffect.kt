package com.gk.apps.passwordmanager.ui.biometricsetup

sealed interface BiometricSetupSideEffect {
    data class NavigateToMasterPasswordSetup(val isBiometricEnabled: Boolean) : BiometricSetupSideEffect
    object NavigateBack : BiometricSetupSideEffect
}
