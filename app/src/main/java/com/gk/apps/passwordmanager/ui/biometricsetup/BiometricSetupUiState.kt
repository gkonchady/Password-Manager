package com.gk.apps.passwordmanager.ui.biometricsetup

import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareStatus

data class BiometricSetupUiState(
    val biometricStatus: BiometricHardwareStatus = BiometricHardwareStatus.AVAILABLE,
    val isBiometricEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val statusMessage: String? = null
)
