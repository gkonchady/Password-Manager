# 09 — Master password login

## Intent

Unlock vault locally with master password.

## Background

Fallback and primary route for users without biometrics.

## Dependencies

[03](03-session-lock.md), [07](07-master-password-setup.md)

## Requirements

### FR-005: Master Password Login

The master password login screen shall serve as the fallback authentication mechanism.

The screen shall include:

- Application logo.
- Master Password text field.
- Show/Hide password icon.
- Unlock button.
- Biometric failure message, where applicable.

Functional requirements:

- Validate the entered master password locally through authenticated vault key decryption.
- Navigate to the Vault Dashboard upon successful authentication.
- Display an error message if the password is incorrect.
- Apply progressive delays to repeated unsuccessful attempts.
- Never log or transmit the master password.
- Keep the vault locked until authentication succeeds.

## UI and state management

Masked field, visibility, Unlock, optional biometric failure message; idle, unlocking, incorrect, throttled, success.

## Security considerations

Load and validate persisted KDF metadata; derive KEK with native PBKDF2 off the UI thread and authenticate via AEAD unwrap; clear temporary secrets; progressive delays are UI defense only, not offline attack protection. No plaintext persistence.

## Out of scope

Remote auth, reset or recovery UI.

## Acceptance criteria

- [ ] Correct password unlocks
- [ ] Wrong password keeps vault locked and shows error
- [ ] Repeated failures increase delay
- [ ] Unlock cannot be submitted concurrently
- [ ] No bottom navigation

## Rough implementation plan

1. Implement form and unlock use case
2. Add injectable delay policy
3. Route success to dashboard
4. Test incorrect password and throttling

## Open decisions

Confirm progressive delay schedule and persistence across restart; propose bounded exponential backoff without destructive lockout.
