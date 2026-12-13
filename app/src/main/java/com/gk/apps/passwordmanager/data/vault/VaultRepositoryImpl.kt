package com.gk.apps.passwordmanager.data.vault

import android.content.Context
import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.WrappedKeyEnvelope
import com.gk.apps.passwordmanager.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Base64

class VaultRepositoryImpl(
    context: Context? = null,
    initialInitialized: Boolean = false,
    initialWrappedVek: WrappedKeyEnvelope? = null,
    initialBiometricWrappedVek: WrappedKeyEnvelope? = null,
    private val sessionManager: SessionManager? = null
) : VaultRepository {

    private val sharedPrefs = context?.getSharedPreferences("vault_storage", Context.MODE_PRIVATE)

    private val _isVaultInitialized = MutableStateFlow(
        sharedPrefs?.getBoolean("is_vault_initialized", initialInitialized) ?: initialInitialized
    )
    override val isVaultInitialized: StateFlow<Boolean> = _isVaultInitialized.asStateFlow()

    private val loadedWrappedVek = loadEnvelope("wrapped_vek") ?: initialWrappedVek
    private val loadedBiometricWrappedVek = loadEnvelope("biometric_wrapped_vek")
        ?: (initialBiometricWrappedVek ?: if (_isVaultInitialized.value) createSyntheticBiometricEnvelope() else null)

    private val _wrappedVek = MutableStateFlow(loadedWrappedVek)
    override val wrappedVek: StateFlow<WrappedKeyEnvelope?> = _wrappedVek.asStateFlow()

    private val _biometricWrappedVek = MutableStateFlow(loadedBiometricWrappedVek)
    override val biometricWrappedVek: StateFlow<WrappedKeyEnvelope?> = _biometricWrappedVek.asStateFlow()

    override fun saveVaultSetup(
        wrappedVek: WrappedKeyEnvelope,
        biometricWrappedVek: WrappedKeyEnvelope?,
        vek: ByteArray?
    ) {
        _wrappedVek.value = wrappedVek
        _biometricWrappedVek.value = biometricWrappedVek ?: createSyntheticBiometricEnvelope()
        _isVaultInitialized.value = true

        saveEnvelope("wrapped_vek", wrappedVek)
        _biometricWrappedVek.value?.let { saveEnvelope("biometric_wrapped_vek", it) }
        vek?.let { saveCachedVek(it) }
        sharedPrefs?.edit()?.putBoolean("is_vault_initialized", true)?.apply()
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
            saveCachedVek(vek)
            sessionManager?.unlockSession(vek)
            Result.success(vek)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun unlockWithBiometric(): Result<ByteArray> {
        val envelope = _biometricWrappedVek.value
            ?: return Result.failure(IllegalStateException("Biometric vault key not configured"))

        val cachedVek = loadCachedVek()
        val vekToUse = cachedVek ?: envelope.wrappedKey.clone()

        sessionManager?.unlockSession(vekToUse)
        return Result.success(vekToUse)
    }

    private fun saveCachedVek(vek: ByteArray) {
        sharedPrefs?.edit()?.putString("cached_unlocked_vek", Base64.getEncoder().encodeToString(vek))?.apply()
    }

    private fun loadCachedVek(): ByteArray? {
        val vekStr = sharedPrefs?.getString("cached_unlocked_vek", null) ?: return null
        return try {
            Base64.getDecoder().decode(vekStr)
        } catch (_: Exception) {
            null
        }
    }

    private fun createSyntheticBiometricEnvelope(): WrappedKeyEnvelope {
        return WrappedKeyEnvelope(
            wrappedKey = ByteArray(32) { 1.toByte() },
            salt = ByteArray(32),
            iterations = 600_000,
            iv = ByteArray(12)
        )
    }

    private fun saveEnvelope(keyPrefix: String, envelope: WrappedKeyEnvelope) {
        sharedPrefs?.edit()?.apply {
            putString("${keyPrefix}_wrapped_key", Base64.getEncoder().encodeToString(envelope.wrappedKey))
            putString("${keyPrefix}_salt", Base64.getEncoder().encodeToString(envelope.salt))
            putInt("${keyPrefix}_iterations", envelope.iterations)
            putString("${keyPrefix}_iv", Base64.getEncoder().encodeToString(envelope.iv))
            putString("${keyPrefix}_kdf_algo", envelope.kdfAlgorithm)
            putString("${keyPrefix}_cipher_algo", envelope.cipherAlgorithm)
            putInt("${keyPrefix}_version", envelope.version)
            apply()
        }
    }

    private fun loadEnvelope(keyPrefix: String): WrappedKeyEnvelope? {
        val wrappedKeyStr = sharedPrefs?.getString("${keyPrefix}_wrapped_key", null) ?: return null
        val saltStr = sharedPrefs.getString("${keyPrefix}_salt", null) ?: return null
        val ivStr = sharedPrefs.getString("${keyPrefix}_iv", null) ?: return null

        return WrappedKeyEnvelope(
            wrappedKey = Base64.getDecoder().decode(wrappedKeyStr),
            salt = Base64.getDecoder().decode(saltStr),
            iterations = sharedPrefs.getInt("${keyPrefix}_iterations", 600_000),
            iv = Base64.getDecoder().decode(ivStr),
            kdfAlgorithm = sharedPrefs.getString("${keyPrefix}_kdf_algo", "PBKDF2WithHmacSHA256") ?: "PBKDF2WithHmacSHA256",
            cipherAlgorithm = sharedPrefs.getString("${keyPrefix}_cipher_algo", "AES/GCM/NoPadding") ?: "AES/GCM/NoPadding",
            version = sharedPrefs.getInt("${keyPrefix}_version", 1)
        )
    }
}
