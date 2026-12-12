package com.gk.apps.passwordmanager.data.credential

import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.EncryptedDataEnvelope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class CredentialRepositoryImpl(
    private val cryptoManager: CryptoManager,
    initialCredentials: List<Credential> = emptyList(),
    private val getActiveVek: () -> ByteArray?
) : CredentialRepository {

    private val entityStorage = ConcurrentHashMap<String, EncryptedCredentialEntity>()

    private val _credentials = MutableStateFlow<List<Credential>>(initialCredentials)
    override val credentials: StateFlow<List<Credential>> = _credentials.asStateFlow()

    fun inspectEntityStorage(): Map<String, EncryptedCredentialEntity> = entityStorage.toMap()

    private fun requireUnlockedVek(): ByteArray {
        return getActiveVek() ?: throw IllegalStateException("Vault is locked")
    }

    override suspend fun getById(id: String): Result<Credential?> {
        val vek = try {
            requireUnlockedVek()
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val entity = entityStorage[id] ?: return Result.success(null)
        return try {
            val decrypted = decryptEntity(entity, vek)
            Result.success(decrypted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun create(name: String, username: String, password: String): Result<Credential> {
        val vek = try {
            requireUnlockedVek()
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val credential = Credential(
            id = id,
            name = name,
            username = username,
            password = password,
            createdAt = now,
            updatedAt = now
        )

        return try {
            val entity = encryptCredential(credential, vek)
            entityStorage[id] = entity
            updateCredentialsFlow(vek)
            Result.success(credential)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun update(credential: Credential): Result<Credential> {
        val vek = try {
            requireUnlockedVek()
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val existing = entityStorage[credential.id]
            ?: return Result.failure(IllegalArgumentException("Credential not found: ${credential.id}"))

        val now = System.currentTimeMillis()
        val updatedCredential = credential.copy(
            createdAt = existing.createdAt, // Preserve original createdAt
            updatedAt = now
        )

        return try {
            val entity = encryptCredential(updatedCredential, vek)
            entityStorage[credential.id] = entity
            updateCredentialsFlow(vek)
            Result.success(updatedCredential)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun insertBatch(credentialsList: List<Credential>): Result<List<Credential>> {
        val vek = try {
            requireUnlockedVek()
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val newEntities = mutableListOf<Pair<String, EncryptedCredentialEntity>>()
        try {
            for (cred in credentialsList) {
                if (cred.name.isBlank()) {
                    throw IllegalArgumentException("Batch failure: credential name cannot be blank")
                }
                val entity = encryptCredential(cred, vek)
                newEntities.add(cred.id to entity)
            }
            // Commit atomically
            for ((id, entity) in newEntities) {
                entityStorage[id] = entity
            }
            updateCredentialsFlow(vek)
            return Result.success(credentialsList)
        } catch (e: Exception) {
            // Rollback — no entities committed
            return Result.failure(e)
        }
    }

    fun clearOnLock() {
        _credentials.value = emptyList()
    }

    private suspend fun updateCredentialsFlow(vek: ByteArray) {
        val list = entityStorage.values.mapNotNull { entity ->
            try {
                decryptEntity(entity, vek)
            } catch (_: Exception) {
                null
            }
        }
        _credentials.value = list
    }

    private suspend fun encryptCredential(credential: Credential, vek: ByteArray): EncryptedCredentialEntity {
        val serialized = "${credential.name}\n${credential.username}\n${credential.password}"
        val envelope = cryptoManager.encrypt(serialized.toByteArray(Charsets.UTF_8), vek)
        return EncryptedCredentialEntity(
            id = credential.id,
            ciphertext = envelope.ciphertext,
            iv = envelope.iv,
            createdAt = credential.createdAt,
            updatedAt = credential.updatedAt
        )
    }

    private suspend fun decryptEntity(entity: EncryptedCredentialEntity, vek: ByteArray): Credential {
        val envelope = EncryptedDataEnvelope(ciphertext = entity.ciphertext, iv = entity.iv)
        val decryptedBytes = cryptoManager.decrypt(envelope, vek)
        val parts = String(decryptedBytes, Charsets.UTF_8).split("\n")
        return Credential(
            id = entity.id,
            name = parts.getOrElse(0) { "" },
            username = parts.getOrElse(1) { "" },
            password = parts.getOrElse(2) { "" },
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
}
