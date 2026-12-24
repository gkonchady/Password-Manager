package com.gk.apps.passwordmanager.data.credential

import kotlinx.coroutines.flow.StateFlow

interface CredentialRepository {
    val credentials: StateFlow<List<Credential>>
    suspend fun getById(id: String): Result<Credential?>
    suspend fun create(name: String, username: String, password: String): Result<Credential>
    suspend fun update(credential: Credential): Result<Credential>
    suspend fun insertBatch(credentialsList: List<Credential>): Result<List<Credential>>
    suspend fun delete(id: String): Result<Unit>
}
