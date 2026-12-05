package com.gk.apps.passwordmanager.data.vault

import com.gk.apps.passwordmanager.crypto.WrappedKeyEnvelope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SyntheticVaultRepository : VaultRepository {

    private val _isVaultInitialized = MutableStateFlow(false)
    override val isVaultInitialized: StateFlow<Boolean> = _isVaultInitialized.asStateFlow()

    private val _wrappedVek = MutableStateFlow<WrappedKeyEnvelope?>(null)
    override val wrappedVek: StateFlow<WrappedKeyEnvelope?> = _wrappedVek.asStateFlow()

    private val _biometricWrappedVek = MutableStateFlow<WrappedKeyEnvelope?>(null)
    override val biometricWrappedVek: StateFlow<WrappedKeyEnvelope?> = _biometricWrappedVek.asStateFlow()

    override fun saveVaultSetup(
        wrappedVek: WrappedKeyEnvelope,
        biometricWrappedVek: WrappedKeyEnvelope?
    ) {
        _wrappedVek.value = wrappedVek
        _biometricWrappedVek.value = biometricWrappedVek
        _isVaultInitialized.value = true
    }
}
