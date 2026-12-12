package com.gk.apps.passwordmanager.data.biometric

class BiometricHardwareHelperImpl(
    private var initialStatus: BiometricHardwareStatus = BiometricHardwareStatus.AVAILABLE
) : BiometricHardwareHelper {

    override fun getBiometricStatus(): BiometricHardwareStatus = initialStatus

    fun setStatus(status: BiometricHardwareStatus) {
        initialStatus = status
    }
}
