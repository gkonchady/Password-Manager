package com.gk.apps.passwordmanager.crypto

import java.util.Arrays

data class EncryptedDataEnvelope(
    val ciphertext: ByteArray,
    val iv: ByteArray,
    val algorithm: String = CryptoPolicy.CIPHER_ALGORITHM,
    val version: Int = CryptoPolicy.CURRENT_VERSION
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncryptedDataEnvelope) return false
        return ciphertext.contentEquals(other.ciphertext) &&
                iv.contentEquals(other.iv) &&
                algorithm == other.algorithm &&
                version == other.version
    }

    override fun hashCode(): Int {
        var result = ciphertext.contentHashCode()
        result = 31 * result + iv.contentHashCode()
        result = 31 * result + algorithm.hashCode()
        result = 31 * result + version
        return result
    }
}

data class WrappedKeyEnvelope(
    val wrappedKey: ByteArray,
    val salt: ByteArray,
    val iterations: Int,
    val iv: ByteArray,
    val kdfAlgorithm: String = CryptoPolicy.KDF_ALGORITHM,
    val cipherAlgorithm: String = CryptoPolicy.CIPHER_ALGORITHM,
    val version: Int = CryptoPolicy.CURRENT_VERSION
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WrappedKeyEnvelope) return false
        return wrappedKey.contentEquals(other.wrappedKey) &&
                salt.contentEquals(other.salt) &&
                iterations == other.iterations &&
                iv.contentEquals(other.iv) &&
                kdfAlgorithm == other.kdfAlgorithm &&
                cipherAlgorithm == other.cipherAlgorithm &&
                version == other.version
    }

    override fun hashCode(): Int {
        var result = wrappedKey.contentHashCode()
        result = 31 * result + salt.contentHashCode()
        result = 31 * result + iterations
        result = 31 * result + iv.contentHashCode()
        result = 31 * result + kdfAlgorithm.hashCode()
        result = 31 * result + cipherAlgorithm.hashCode()
        result = 31 * result + version
        return result
    }

    fun wipe() {
        Arrays.fill(wrappedKey, 0.toByte())
        Arrays.fill(salt, 0.toByte())
        Arrays.fill(iv, 0.toByte())
    }
}
