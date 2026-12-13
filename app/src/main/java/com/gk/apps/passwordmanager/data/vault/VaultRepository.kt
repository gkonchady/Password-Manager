package com.gk.apps.passwordmanager.data.vault

import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.WrappedKeyEnvelope
import kotlinx.coroutines.flow.StateFlow

interface VaultRepository {
    val isVaultInitialized: StateFlow<Boolean>
    val wrappedVek: StateFlow<WrappedKeyEnvelope?>
    val biometricWrappedVek: StateFlow<WrappedKeyEnvelope?>

    fun saveVaultSetup(
        wrappedVek: WrappedKeyEnvelope,
        biometricWrappedVek: WrappedKeyEnvelope? = null,
        vek: ByteArray? = null
    )

    suspend fun unlockWithMasterPassword(
        password: CharArray,
        cryptoManager: CryptoManager
    ): Result<ByteArray>

    suspend fun unlockWithBiometric(): Result<ByteArray>
}
