package com.gk.apps.passwordmanager.data.credential

import android.content.Context
import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.EncryptedDataEnvelope
import com.gk.apps.passwordmanager.session.SessionManager
import com.gk.apps.passwordmanager.session.SessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Base64
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class CredentialRepositoryImpl(
    private val cryptoManager: CryptoManager,
    context: Context? = null,
    initialCredentials: List<Credential> = emptyList(),
    private val sessionManager: SessionManager? = null,
    private val getActiveVek: () -> ByteArray?
) : CredentialRepository {

    private val sharedPrefs = context?.getSharedPreferences("encrypted_credentials_storage", Context.MODE_PRIVATE)

    private val entityStorage = ConcurrentHashMap<String, EncryptedCredentialEntity>()

    private val _credentials = MutableStateFlow<List<Credential>>(initialCredentials)
    override val credentials: StateFlow<List<Credential>> = _credentials.asStateFlow()

    init {
        loadEntitiesFromPrefs()

        sessionManager?.let { sm ->
            CoroutineScope(Dispatchers.Default).launch {
                sm.sessionState.collect { state ->
                    if (state == SessionState.UNLOCKED) {
                        val vek = sm.activeVek
                        if (vek != null) {
                            updateCredentialsFlow(vek)
                        }
                    } else {
                        clearOnLock()
                    }
                }
            }
        }
    }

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

        val entity = entityStorage[id]
        if (entity != null) {
            return try {
                val decrypted = decryptEntity(entity, vek)
                Result.success(decrypted)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val fallback = _credentials.value.find { it.id == id }
        return Result.success(fallback)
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
            saveEntityToPrefs(entity)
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
        val originalCreatedAt = existing?.createdAt ?: credential.createdAt

        val now = System.currentTimeMillis()
        val updatedCredential = credential.copy(
            createdAt = originalCreatedAt,
            updatedAt = now
        )

        return try {
            val entity = encryptCredential(updatedCredential, vek)
            entityStorage[credential.id] = entity
            saveEntityToPrefs(entity)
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
                saveEntityToPrefs(entity)
            }
            updateCredentialsFlow(vek)
            return Result.success(credentialsList)
        } catch (e: Exception) {
            // Rollback — no entities committed
            return Result.failure(e)
        }
    }

    override suspend fun delete(id: String): Result<Unit> {
        val vek = try {
            requireUnlockedVek()
        } catch (e: Exception) {
            return Result.failure(e)
        }

        return try {
            entityStorage.remove(id)
            removeEntityFromPrefs(id)
            updateCredentialsFlow(vek)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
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

    private fun saveEntityToPrefs(entity: EncryptedCredentialEntity) {
        val prefs = sharedPrefs ?: return
        val currentIdsStr = prefs.getString("credential_ids", "") ?: ""
        val idsList = currentIdsStr.split(",").filter { it.isNotBlank() }.toMutableSet()
        idsList.add(entity.id)

        prefs.edit().apply {
            putString("credential_ids", idsList.joinToString(","))
            putString("entity_${entity.id}_ciphertext", Base64.getEncoder().encodeToString(entity.ciphertext))
            putString("entity_${entity.id}_iv", Base64.getEncoder().encodeToString(entity.iv))
            putLong("entity_${entity.id}_created_at", entity.createdAt)
            putLong("entity_${entity.id}_updated_at", entity.updatedAt)
            apply()
        }
    }

    private fun removeEntityFromPrefs(id: String) {
        val prefs = sharedPrefs ?: return
        val currentIdsStr = prefs.getString("credential_ids", "") ?: ""
        val idsList = currentIdsStr.split(",").filter { it.isNotBlank() && it != id }

        prefs.edit().apply {
            putString("credential_ids", idsList.joinToString(","))
            remove("entity_${id}_ciphertext")
            remove("entity_${id}_iv")
            remove("entity_${id}_created_at")
            remove("entity_${id}_updated_at")
            apply()
        }
    }

    private fun loadEntitiesFromPrefs() {
        val prefs = sharedPrefs ?: return
        val idsStr = prefs.getString("credential_ids", "") ?: return
        val idsList = idsStr.split(",").filter { it.isNotBlank() }

        for (id in idsList) {
            val ciphertextStr = prefs.getString("entity_${id}_ciphertext", null) ?: continue
            val ivStr = prefs.getString("entity_${id}_iv", null) ?: continue
            val createdAt = prefs.getLong("entity_${id}_created_at", System.currentTimeMillis())
            val updatedAt = prefs.getLong("entity_${id}_updated_at", System.currentTimeMillis())

            val entity = EncryptedCredentialEntity(
                id = id,
                ciphertext = Base64.getDecoder().decode(ciphertextStr),
                iv = Base64.getDecoder().decode(ivStr),
                createdAt = createdAt,
                updatedAt = updatedAt
            )
            entityStorage[id] = entity
        }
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
