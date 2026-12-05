package com.gk.apps.passwordmanager.crypto

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import javax.crypto.AEADBadTagException

@OptIn(ExperimentalCoroutinesApi::class)
class NativeCryptoManagerTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var cryptoManager: NativeCryptoManager

    @Before
    fun setUp() {
        cryptoManager = NativeCryptoManager(dispatcher = testDispatcher)
    }

    @Test
    fun `generateSalt returns 32 random bytes`() {
        val salt1 = cryptoManager.generateSalt()
        val salt2 = cryptoManager.generateSalt()

        assertEquals(CryptoPolicy.SALT_SIZE_BYTES, salt1.size)
        assertEquals(CryptoPolicy.SALT_SIZE_BYTES, salt2.size)
        assertFalse(salt1.contentEquals(salt2))
    }

    @Test
    fun `generateVek returns 32 random bytes`() {
        val vek1 = cryptoManager.generateVek()
        val vek2 = cryptoManager.generateVek()

        assertEquals(32, vek1.size)
        assertEquals(32, vek2.size)
        assertFalse(vek1.contentEquals(vek2))
    }

    @Test
    fun `deriveKek creates deterministic key for same password salt iterations`() = runTest(testDispatcher) {
        val password = "StrongMasterPassword123!".toCharArray()
        val salt = cryptoManager.generateSalt()

        val kek1 = cryptoManager.deriveKek(password, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val kek2 = cryptoManager.deriveKek(password, salt, CryptoPolicy.DEFAULT_ITERATIONS)

        assertEquals(32, kek1.size)
        assertArrayEquals(kek1, kek2)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `deriveKek rejects iteration count below policy minimum`() = runTest(testDispatcher) {
        val password = "TestPassword123!".toCharArray()
        val salt = cryptoManager.generateSalt()

        cryptoManager.deriveKek(password, salt, 500_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `deriveKek rejects iteration count above policy maximum`() = runTest(testDispatcher) {
        val password = "TestPassword123!".toCharArray()
        val salt = cryptoManager.generateSalt()

        cryptoManager.deriveKek(password, salt, 6_000_000)
    }

    @Test
    fun `wrapKey and unwrapKey with correct password unwraps VEK`() = runTest(testDispatcher) {
        val password = "MyMasterPassword456!".toCharArray()
        val salt = cryptoManager.generateSalt()
        val kek = cryptoManager.deriveKek(password, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val vek = cryptoManager.generateVek()

        val wrappedEnvelope = cryptoManager.wrapKey(vek, kek, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val unwrappedVek = cryptoManager.unwrapKey(wrappedEnvelope, kek)

        assertArrayEquals(vek, unwrappedVek)
    }

    @Test(expected = AEADBadTagException::class)
    fun `unwrapKey with wrong kek fails decryption`() = runTest(testDispatcher) {
        val password1 = "CorrectPassword123!".toCharArray()
        val password2 = "WrongPassword123!".toCharArray()
        val salt = cryptoManager.generateSalt()

        val kekCorrect = cryptoManager.deriveKek(password1, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val kekWrong = cryptoManager.deriveKek(password2, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val vek = cryptoManager.generateVek()

        val envelope = cryptoManager.wrapKey(vek, kekCorrect, salt, CryptoPolicy.DEFAULT_ITERATIONS)

        cryptoManager.unwrapKey(envelope, kekWrong)
    }

    @Test(expected = AEADBadTagException::class)
    fun `unwrapKey with tampered ciphertext fails`() = runTest(testDispatcher) {
        val password = "MasterPassword789!".toCharArray()
        val salt = cryptoManager.generateSalt()
        val kek = cryptoManager.deriveKek(password, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val vek = cryptoManager.generateVek()

        val envelope = cryptoManager.wrapKey(vek, kek, salt, CryptoPolicy.DEFAULT_ITERATIONS)
        val tamperedBytes = envelope.wrappedKey.clone()
        tamperedBytes[0] = (tamperedBytes[0].toInt() xor 0xFF).toByte()

        val tamperedEnvelope = envelope.copy(wrappedKey = tamperedBytes)

        cryptoManager.unwrapKey(tamperedEnvelope, kek)
    }

    @Test
    fun `encrypt and decrypt successfully restores plaintext`() = runTest(testDispatcher) {
        val vek = cryptoManager.generateVek()
        val plaintext = "Sensitive Vault Record Data".toByteArray()

        val envelope = cryptoManager.encrypt(plaintext, vek)
        val decrypted = cryptoManager.decrypt(envelope, vek)

        assertArrayEquals(plaintext, decrypted)
    }

    @Test
    fun `encrypting same plaintext twice produces distinct IVs and ciphertexts`() = runTest(testDispatcher) {
        val vek = cryptoManager.generateVek()
        val plaintext = "Identical Payload".toByteArray()

        val env1 = cryptoManager.encrypt(plaintext, vek)
        val env2 = cryptoManager.encrypt(plaintext, vek)

        assertFalse(env1.iv.contentEquals(env2.iv))
        assertFalse(env1.ciphertext.contentEquals(env2.ciphertext))
    }
}
