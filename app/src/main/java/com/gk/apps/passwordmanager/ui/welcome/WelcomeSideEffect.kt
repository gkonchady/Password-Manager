package com.gk.apps.passwordmanager.ui.welcome

sealed interface WelcomeSideEffect {
    data object NavigateToBiometricSetup : WelcomeSideEffect
}
