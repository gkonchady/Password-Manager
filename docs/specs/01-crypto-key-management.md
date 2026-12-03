# 01 — Cryptography and key management

## Intent

Provide one reviewed cryptographic boundary for all vault operations.

## Background

Master password and biometric unlock must release actual vault key material, not just UI access.

## Requirements

### NFR-001: Data Encryption

- Encrypt all sensitive credential data on the client before persistence.
- Use authenticated encryption such as AES-256-GCM.
- Use native `SecretKeyFactory` with `PBKDF2WithHmacSHA256` for master password-based key derivation.
- Use at least 600,000 iterations; target 1,000,000 subject to device benchmarking (approximately 500–1,000 ms, not a hard maximum). Never silently reduce below the minimum.
- Generate a unique 32-byte random salt per vault initialization using `SecureRandom`; persist it and the iteration count. Derive a 256-bit key encryption key (KEK).
- Generate an independent random 256-bit vault encryption key (VEK); wrap it with the KEK using AES-256-GCM. Use a separate Android Keystore authentication-bound wrapper for biometric access.
- Persist versioned KDF and encryption metadata; reject unsupported algorithms, invalid lengths and out-of-policy iteration counts before derivation. Execute KDF off the UI thread.
- Use native Android/JCA cryptographic APIs; no external cryptography libraries without explicit approval. AndroidX first-party integration libraries remain permitted.
- Generate unique random vault encryption keys.
- Use unique encryption nonces.
- Use established platform cryptographic implementations; do not add third-party cryptographic dependencies without approval.
- Do not implement custom cryptographic algorithms.

### NFR-002: Secure Key Management

- Use Android Keystore for device-protected cryptographic keys.
- Use biometric authentication to authorize cryptographic key access.
- Never store plaintext master passwords.
- Never store unprotected vault encryption keys in SharedPreferences, DataStore or the local database.
- Invalidate biometric-protected access when required by biometric enrollment or device security changes.
- Require master password authentication when biometric-protected access becomes unavailable.

## UI and state management

No screen; proposed interfaces initialize, unlockWithPassword, unlockWithBiometric, encrypt, decrypt, lock. Version encrypted envelopes and KDF parameters.

## Security considerations

Use the random VEK wrapped with the PBKDF2-derived KEK and a separate Keystore-backed biometric wrapper. Use `Cipher` with `AES/GCM/NoPadding`, fresh 96-bit nonces and 128-bit authentication tags; bind record identity and envelope purpose/version using unambiguous authenticated metadata. For Keystore encryption use provider-generated IVs. Use `BiometricPrompt.CryptoObject` with an authentication-per-use key; use API-appropriate Keystore configuration and test invalidation. Fail closed on tampering. Clear temporary password/key buffers where practical; JVM cleanup is best-effort. Never retain the KEK after wrapping/unwrapping. Do not store a separate password verifier.

PBKDF2 is not memory-hard; offline guessing is possible if the wrapped key is stolen. Encourage a strong randomly generated five- or six-word passphrase; UI throttling does not mitigate offline attacks. Persist KDF parameters per wrapper so future upgrades can rewrap the VEK after successful password authentication without re-encrypting records. Define and review the exact envelope encoding, password character handling and accepted iteration upper bound (proposed 5,000,000) before implementation.

## Out of scope

Custom crypto, cloud sync, recovery protocol not specified.

## Acceptance criteria

- [ ] Published PBKDF2-HMAC-SHA256 test vectors pass; production policy rejects weak or excessive iteration counts and invalid metadata
- [ ] Salt and iteration count survive restart; KDF runs off main thread; no external crypto dependency
- [ ] Correct password unwraps key; incorrect password and tampered ciphertext fail
- [ ] Same plaintext encrypted twice uses distinct nonces
- [ ] Biometric authorization is bound to cryptographic operation
- [ ] No raw key or master password in persistent storage
- [ ] Keystore invalidation requires master password

## Rough implementation plan

1. Implement native JCA PBKDF2 and AES-GCM using SecureRandom; benchmark on target devices
2. Define versioned envelope and key wrapping
3. Implement Keystore integration
4. Test known vectors, tampering and invalidation

## Open decisions

Confirm benchmarked iteration count, defensive upper bound, envelope format and recovery strategy before real credentials. Native JCA is the selected implementation; no external crypto library is planned.
