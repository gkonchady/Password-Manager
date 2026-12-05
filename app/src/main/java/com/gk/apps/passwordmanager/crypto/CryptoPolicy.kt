package com.gk.apps.passwordmanager.crypto

object CryptoPolicy {
    const val CURRENT_VERSION = 1

    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val CIPHER_ALGORITHM = "AES/GCM/NoPadding"
    const val KEY_ALGORITHM_AES = "AES"

    const val MIN_ITERATIONS = 600_000
    const val MAX_ITERATIONS = 5_000_000
    const val DEFAULT_ITERATIONS = 600_000

    const val SALT_SIZE_BYTES = 32
    const val KEY_SIZE_BITS = 256
    const val IV_SIZE_BYTES = 12 // 96-bit IV
    const val TAG_SIZE_BITS = 128 // 128-bit authentication tag

    fun validateKdfPolicy(
        iterations: Int,
        salt: ByteArray,
        algorithm: String
    ) {
        require(algorithm == KDF_ALGORITHM) {
            "Unsupported KDF algorithm: $algorithm. Expected: $KDF_ALGORITHM"
        }
        require(iterations in MIN_ITERATIONS..MAX_ITERATIONS) {
            "KDF iterations ($iterations) out of policy range [$MIN_ITERATIONS, $MAX_ITERATIONS]"
        }
        require(salt.size >= SALT_SIZE_BYTES) {
            "Salt size (${salt.size} bytes) below minimum policy ($SALT_SIZE_BYTES bytes)"
        }
    }

    fun validateEncryptionPolicy(algorithm: String) {
        require(algorithm == CIPHER_ALGORITHM) {
            "Unsupported encryption algorithm: $algorithm. Expected: $CIPHER_ALGORITHM"
        }
    }
}
