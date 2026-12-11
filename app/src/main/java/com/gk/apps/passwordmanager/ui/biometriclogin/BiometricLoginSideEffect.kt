package com.gk.apps.passwordmanager.ui.biometriclogin

sealed interface BiometricLoginSideEffect {
    object TriggerBiometricPrompt : BiometricLoginSideEffect
    object NavigateToVaultDashboard : BiometricLoginSideEffect
    object NavigateToMasterPasswordLogin : BiometricLoginSideEffect
}
