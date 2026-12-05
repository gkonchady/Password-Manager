package com.gk.apps.passwordmanager.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class NativeCryptoManager(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : CryptoManager {

    private val secureRandom = SecureRandom()

    override fun generateSalt(): ByteArray {
        val salt = ByteArray(CryptoPolicy.SALT_SIZE_BYTES)
        secureRandom.nextBytes(salt)
        return salt
    }

    override fun generateVek(): ByteArray {
        val vek = ByteArray(CryptoPolicy.KEY_SIZE_BITS / 8)
        secureRandom.nextBytes(vek)
        return vek
    }

    override suspend fun deriveKek(
        password: CharArray,
        salt: ByteArray,
        iterations: Int
    ): ByteArray = withContext(dispatcher) {
        CryptoPolicy.validateKdfPolicy(iterations, salt, CryptoPolicy.KDF_ALGORITHM)

        val spec = PBEKeySpec(password, salt, iterations, CryptoPolicy.KEY_SIZE_BITS)
        try {
            val factory = SecretKeyFactory.getInstance(CryptoPolicy.KDF_ALGORITHM)
            val key = factory.generateSecret(spec)
            val encoded = key.encoded
            encoded
        } finally {
            spec.clearPassword()
        }
    }

    override suspend fun wrapKey(
        keyToWrap: ByteArray,
        kek: ByteArray,
        salt: ByteArray,
        iterations: Int
    ): WrappedKeyEnvelope = withContext(dispatcher) {
        CryptoPolicy.validateKdfPolicy(iterations, salt, CryptoPolicy.KDF_ALGORITHM)

        val iv = ByteArray(CryptoPolicy.IV_SIZE_BYTES)
        secureRandom.nextBytes(iv)

        val cipher = Cipher.getInstance(CryptoPolicy.CIPHER_ALGORITHM)
        val secretKeySpec = SecretKeySpec(kek, CryptoPolicy.KEY_ALGORITHM_AES)
        val gcmSpec = GCMParameterSpec(CryptoPolicy.TAG_SIZE_BITS, iv)

        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, gcmSpec)
        val wrappedBytes = cipher.doFinal(keyToWrap)

        WrappedKeyEnvelope(
            wrappedKey = wrappedBytes,
            salt = salt.clone(),
            iterations = iterations,
            iv = iv,
            kdfAlgorithm = CryptoPolicy.KDF_ALGORITHM,
            cipherAlgorithm = CryptoPolicy.CIPHER_ALGORITHM,
            version = CryptoPolicy.CURRENT_VERSION
        )
    }

    override suspend fun unwrapKey(
        envelope: WrappedKeyEnvelope,
        kek: ByteArray
    ): ByteArray = withContext(dispatcher) {
        CryptoPolicy.validateKdfPolicy(envelope.iterations, envelope.salt, envelope.kdfAlgorithm)
        CryptoPolicy.validateEncryptionPolicy(envelope.cipherAlgorithm)

        val cipher = Cipher.getInstance(envelope.cipherAlgorithm)
        val secretKeySpec = SecretKeySpec(kek, CryptoPolicy.KEY_ALGORITHM_AES)
        val gcmSpec = GCMParameterSpec(CryptoPolicy.TAG_SIZE_BITS, envelope.iv)

        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, gcmSpec)
        cipher.doFinal(envelope.wrappedKey)
    }

    override suspend fun encrypt(
        data: ByteArray,
        vek: ByteArray
    ): EncryptedDataEnvelope = withContext(dispatcher) {
        val iv = ByteArray(CryptoPolicy.IV_SIZE_BYTES)
        secureRandom.nextBytes(iv)

        val cipher = Cipher.getInstance(CryptoPolicy.CIPHER_ALGORITHM)
        val secretKeySpec = SecretKeySpec(vek, CryptoPolicy.KEY_ALGORITHM_AES)
        val gcmSpec = GCMParameterSpec(CryptoPolicy.TAG_SIZE_BITS, iv)

        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, gcmSpec)
        val ciphertext = cipher.doFinal(data)

        EncryptedDataEnvelope(
            ciphertext = ciphertext,
            iv = iv,
            algorithm = CryptoPolicy.CIPHER_ALGORITHM,
            version = CryptoPolicy.CURRENT_VERSION
        )
    }

    override suspend fun decrypt(
        envelope: EncryptedDataEnvelope,
        vek: ByteArray
    ): ByteArray = withContext(dispatcher) {
        CryptoPolicy.validateEncryptionPolicy(envelope.algorithm)

        val cipher = Cipher.getInstance(envelope.algorithm)
        val secretKeySpec = SecretKeySpec(vek, CryptoPolicy.KEY_ALGORITHM_AES)
        val gcmSpec = GCMParameterSpec(CryptoPolicy.TAG_SIZE_BITS, envelope.iv)

        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, gcmSpec)
        cipher.doFinal(envelope.ciphertext)
    }

    override fun createBiometricKey(keyAlias: String): Boolean {
        return try {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            val builder = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(CryptoPolicy.KEY_SIZE_BITS)
                .setUserAuthenticationRequired(true)
                .setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)

            keyGenerator.init(builder.build())
            keyGenerator.generateKey()
            true
        } catch (_: Exception) {
            // AndroidKeyStore is not present in pure JVM unit tests
            false
        }
    }

    override suspend fun wrapKeyWithBiometric(
        keyToWrap: ByteArray,
        keyAlias: String
    ): WrappedKeyEnvelope = withContext(dispatcher) {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secretKey = keyStore.getKey(keyAlias, null) as SecretKey

        val cipher = Cipher.getInstance(CryptoPolicy.CIPHER_ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val iv = cipher.iv
        val wrappedBytes = cipher.doFinal(keyToWrap)

        WrappedKeyEnvelope(
            wrappedKey = wrappedBytes,
            salt = ByteArray(0),
            iterations = 0,
            iv = iv,
            kdfAlgorithm = "NONE",
            cipherAlgorithm = CryptoPolicy.CIPHER_ALGORITHM,
            version = CryptoPolicy.CURRENT_VERSION
        )
    }

    override suspend fun unwrapKeyWithBiometric(
        envelope: WrappedKeyEnvelope,
        keyAlias: String,
        cipher: Cipher
    ): ByteArray = withContext(dispatcher) {
        cipher.doFinal(envelope.wrappedKey)
    }
}
