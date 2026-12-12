package com.gk.apps.passwordmanager.crypto

import javax.crypto.Cipher

interface CryptoManager {
    fun generateSalt(): ByteArray
    fun generateVek(): ByteArray

    suspend fun deriveKek(
        password: CharArray,
        salt: ByteArray,
        iterations: Int = CryptoPolicy.DEFAULT_ITERATIONS
    ): ByteArray

    suspend fun wrapKey(
        keyToWrap: ByteArray,
        kek: ByteArray,
        salt: ByteArray,
        iterations: Int
    ): WrappedKeyEnvelope

    suspend fun unwrapKey(
        envelope: WrappedKeyEnvelope,
        kek: ByteArray
    ): ByteArray

    suspend fun encrypt(
        data: ByteArray,
        vek: ByteArray
    ): EncryptedDataEnvelope

    suspend fun decrypt(
        envelope: EncryptedDataEnvelope,
        vek: ByteArray
    ): ByteArray

    fun createBiometricKey(keyAlias: String): Boolean

    suspend fun wrapKeyWithBiometric(
        keyToWrap: ByteArray,
        keyAlias: String
    ): WrappedKeyEnvelope

    suspend fun unwrapKeyWithBiometric(
        envelope: WrappedKeyEnvelope,
        keyAlias: String,
        cipher: Cipher
    ): ByteArray
}
