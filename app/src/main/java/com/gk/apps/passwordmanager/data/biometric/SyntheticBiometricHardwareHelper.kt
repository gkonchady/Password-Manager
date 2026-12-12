package com.gk.apps.passwordmanager.data.biometric

class SyntheticBiometricHardwareHelper(
    private var initialStatus: BiometricHardwareStatus = BiometricHardwareStatus.AVAILABLE
) : BiometricHardwareHelper {

    override fun getBiometricStatus(): BiometricHardwareStatus = initialStatus

    fun setStatus(status: BiometricHardwareStatus) {
        initialStatus = status
    }
}
