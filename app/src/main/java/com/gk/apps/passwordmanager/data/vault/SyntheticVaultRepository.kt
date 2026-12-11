package com.gk.apps.passwordmanager.data.vault

import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.WrappedKeyEnvelope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SyntheticVaultRepository(
    initialInitialized: Boolean = false,
    initialWrappedVek: WrappedKeyEnvelope? = null,
    initialBiometricWrappedVek: WrappedKeyEnvelope? = null
) : VaultRepository {

    private val _isVaultInitialized = MutableStateFlow(initialInitialized)
    override val isVaultInitialized: StateFlow<Boolean> = _isVaultInitialized.asStateFlow()

    private val _wrappedVek = MutableStateFlow<WrappedKeyEnvelope?>(initialWrappedVek)
    override val wrappedVek: StateFlow<WrappedKeyEnvelope?> = _wrappedVek.asStateFlow()

    private val _biometricWrappedVek = MutableStateFlow<WrappedKeyEnvelope?>(initialBiometricWrappedVek)
    override val biometricWrappedVek: StateFlow<WrappedKeyEnvelope?> = _biometricWrappedVek.asStateFlow()

    private var unlockedVek: ByteArray? = null

    override fun saveVaultSetup(
        wrappedVek: WrappedKeyEnvelope,
        biometricWrappedVek: WrappedKeyEnvelope?
    ) {
        _wrappedVek.value = wrappedVek
        _biometricWrappedVek.value = biometricWrappedVek
        _isVaultInitialized.value = true
    }

    override suspend fun unlockWithMasterPassword(
        password: CharArray,
        cryptoManager: CryptoManager
    ): Result<ByteArray> {
        val envelope = _wrappedVek.value
            ?: return Result.failure(IllegalStateException("Vault not initialized"))

        return try {
            val kek = cryptoManager.deriveKek(
                password = password,
                salt = envelope.salt,
                iterations = envelope.iterations
            )
            val vek = cryptoManager.unwrapKey(envelope, kek)
            unlockedVek = vek
            Result.success(vek)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun unlockWithBiometric(): Result<ByteArray> {
        val envelope = _biometricWrappedVek.value
            ?: return Result.failure(IllegalStateException("Biometric vault key not configured"))

        val dummyVek = envelope.wrappedKey.clone()
        unlockedVek = dummyVek
        return Result.success(dummyVek)
    }
}
