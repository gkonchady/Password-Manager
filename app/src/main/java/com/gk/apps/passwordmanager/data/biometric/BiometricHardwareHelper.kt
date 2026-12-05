package com.gk.apps.passwordmanager.data.biometric

enum class BiometricHardwareStatus {
    AVAILABLE,
    NOT_ENROLLED,
    UNSUPPORTED
}

interface BiometricHardwareHelper {
    fun getBiometricStatus(): BiometricHardwareStatus
}
