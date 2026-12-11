package com.gk.apps.passwordmanager.ui.biometriclogin

sealed interface BiometricLoginEvent {
    object OnBiometricPromptRequested : BiometricLoginEvent
    object OnBiometricSuccess : BiometricLoginEvent
    object OnBiometricFailed : BiometricLoginEvent
    object OnUseMasterPasswordClicked : BiometricLoginEvent
}
