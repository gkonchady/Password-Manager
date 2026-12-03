# 02 — Encrypted credential storage

## Intent

Provide transactional persistence for vault CRUD subset.

## Background

Source Data Model: id UUID, name, username, password, createdAt, updatedAt; only unlocked logical data is plaintext.

## Requirements

See the implementation requirements below.

## UI and state management

Proposed Room repository: observe, getById, create, update, insertBatch. Persist ciphertext envelope and minimal operational metadata; preserve ID and createdAt on edit.

Persist versioned vault metadata separately from credential envelopes: cryptoVersion, kdfAlgorithm, kdfIterations, kdfSalt, wrappedVaultKey (including tag), wrappedVaultKeyNonce, and optional biometricWrappedVaultKey (including tag), biometricNonce and biometricKeyAlias. Never persist the raw KEK or VEK. Validate metadata through the crypto boundary; commit initialization atomically or recover safely.

## Security considerations

Encrypt before database writes; no plaintext columns, indexes, journals or backups. Reject access while locked; coordinate transactions with session invalidation.

## Out of scope

Delete, cloud synchronization, shared vault, duplicate policy.

## Acceptance criteria

- [ ] Database inspection finds no plaintext credential values
- [ ] Create and update survive restart after unlock
- [ ] Batch failure rolls back all writes
- [ ] Locked repository denies decrypted access
- [ ] IDs and timestamps follow data model

## Rough implementation plan

1. Define logical and encrypted entities
2. Implement DAO and repository
3. Integrate crypto and transactional batch writes
4. Test persistence and failure injection
