package com.gk.apps.passwordmanager.data.credential

import com.gk.apps.passwordmanager.crypto.CryptoManagerImpl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CredentialRepositoryTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var cryptoManager: CryptoManagerImpl
    private lateinit var vek: ByteArray
    private var activeVekSupplier: () -> ByteArray? = { vek }

    @Before
    fun setUp() {
        cryptoManager = CryptoManagerImpl(dispatcher = testDispatcher)
        vek = cryptoManager.generateVek()
    }

    @Test
    fun `database inspection finds no plaintext credential values`() = runTest(testDispatcher) {
        val repository = CredentialRepositoryImpl(cryptoManager) { activeVekSupplier() }

        val createdResult = repository.create("Google", "user@gmail.com", "SecretPass123!")
        assertTrue(createdResult.isSuccess)

        val storage = repository.inspectEntityStorage()
        assertEquals(1, storage.size)

        val entity = storage.values.first()
        val ciphertextString = String(entity.ciphertext, Charsets.ISO_8859_1)

        assertFalse(ciphertextString.contains("Google"))
        assertFalse(ciphertextString.contains("user@gmail.com"))
        assertFalse(ciphertextString.contains("SecretPass123!"))
    }

    @Test
    fun `create and update preserve ID and createdAt timestamp`() = runTest(testDispatcher) {
        val repository = CredentialRepositoryImpl(cryptoManager) { activeVekSupplier() }

        val created = repository.create("GitHub", "dev", "InitialPass123!").getOrThrow()
        val initialCreatedAt = created.createdAt

        val updatedInput = created.copy(name = "GitHub Enterprise", password = "NewPass456!")
        val updated = repository.update(updatedInput).getOrThrow()

        assertEquals(created.id, updated.id)
        assertEquals(initialCreatedAt, updated.createdAt)
        assertEquals("GitHub Enterprise", updated.name)

        val retrieved = repository.getById(created.id).getOrThrow()
        assertNotNull(retrieved)
        assertEquals("NewPass456!", retrieved?.password)
    }

    @Test
    fun `delete removes credential from entity storage and credentials flow`() = runTest(testDispatcher) {
        val repository = CredentialRepositoryImpl(cryptoManager) { activeVekSupplier() }

        val created = repository.create("Netflix", "user@netflix.com", "SecretPass123!").getOrThrow()
        assertEquals(1, repository.inspectEntityStorage().size)

        val deleteResult = repository.delete(created.id)
        assertTrue(deleteResult.isSuccess)

        assertTrue(repository.inspectEntityStorage().isEmpty())
        val retrieved = repository.getById(created.id).getOrThrow()
        assertNull(retrieved)
    }

    @Test
    fun `batch failure rolls back all writes`() = runTest(testDispatcher) {
        val repository = CredentialRepositoryImpl(cryptoManager) { activeVekSupplier() }

        val validItem = Credential(name = "Valid", username = "u1", password = "p1")
        val invalidItem = Credential(name = "", username = "u2", password = "p2") // Blank name triggers failure

        val batchResult = repository.insertBatch(listOf(validItem, invalidItem))
        assertTrue(batchResult.isFailure)

        val storage = repository.inspectEntityStorage()
        assertTrue(storage.isEmpty()) // Complete rollback
    }

    @Test
    fun `locked repository denies decrypted access`() = runTest(testDispatcher) {
        var isLocked = false
        val repository = CredentialRepositoryImpl(cryptoManager) {
            if (isLocked) null else vek
        }

        val created = repository.create("Bank", "user", "BankPass123!").getOrThrow()

        // Lock vault
        isLocked = true

        val getResult = repository.getById(created.id)
        assertTrue(getResult.isFailure)

        val createResult = repository.create("NewApp", "user", "Pass!")
        assertTrue(createResult.isFailure)
    }
}
