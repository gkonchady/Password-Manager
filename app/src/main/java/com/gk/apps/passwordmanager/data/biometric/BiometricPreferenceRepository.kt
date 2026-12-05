package com.gk.apps.passwordmanager.data.biometric

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface BiometricPreferenceRepository {
    val isBiometricEnabled: StateFlow<Boolean>
    fun setBiometricEnabled(enabled: Boolean)
}

class SyntheticBiometricPreferenceRepository(
    initialEnabled: Boolean = true
) : BiometricPreferenceRepository {

    private val _isBiometricEnabled = MutableStateFlow(initialEnabled)
    override val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    override fun setBiometricEnabled(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
    }
}
