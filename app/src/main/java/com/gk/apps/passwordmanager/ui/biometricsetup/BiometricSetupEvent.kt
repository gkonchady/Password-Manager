package com.gk.apps.passwordmanager.ui.biometricsetup

sealed interface BiometricSetupEvent {
    data class OnToggleBiometric(val enabled: Boolean) : BiometricSetupEvent
    object OnContinueClicked : BiometricSetupEvent
    object OnBackClicked : BiometricSetupEvent
}
