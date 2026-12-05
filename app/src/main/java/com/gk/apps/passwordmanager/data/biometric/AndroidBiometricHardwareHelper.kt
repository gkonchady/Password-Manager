package com.gk.apps.passwordmanager.data.biometric

import android.content.Context
import android.hardware.biometrics.BiometricManager

class AndroidBiometricHardwareHelper(
    private val context: Context
) : BiometricHardwareHelper {

    override fun getBiometricStatus(): BiometricHardwareStatus {
        val manager = context.getSystemService(BiometricManager::class.java)
            ?: return BiometricHardwareStatus.UNSUPPORTED

        return when (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricHardwareStatus.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricHardwareStatus.NOT_ENROLLED
            else -> BiometricHardwareStatus.UNSUPPORTED
        }
    }
}
