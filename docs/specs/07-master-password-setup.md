# 07 — Master password setup

## Intent

Initialize vault securely and finish onboarding.

## Background

Step two; master password is mandatory even with biometrics.

## Dependencies

[01](01-crypto-key-management.md), [03](03-session-lock.md), [06](06-biometric-setup.md)

## Requirements

### FR-003: Master Password Setup

Display the second step of the security setup process.

The screen shall include:

- Master Password text field.
- Confirm Master Password text field.
- Show/Hide password icons.
- Password requirements.
- Finish Setup button.

Validation requirements:

- Master password must contain at least 12 characters.
- Encourage long, strong and unique passphrases.
- Both password fields must match.
- Password fields must be masked by default.
- Finish Setup shall remain disabled until all validation requirements are satisfied.

Upon successful setup:

- Generate and securely configure the vault encryption keys.
- Configure biometric-protected vault access, if enabled.
- Mark onboarding as complete.
- Navigate the user to the Vault Dashboard.

The master password shall never be stored or transmitted in plaintext.

## UI and state management

Two masked fields, independent visibility controls, requirements and Finish Setup; invalid, ready, saving, error states.

## Security considerations

Do not trim or silently alter master password; no saved state. Setup completion only after durable key initialization; handle partial failure without overwriting existing vault.

## Acceptance criteria

- [ ] 11 characters rejected; 12 matching characters accepted
- [ ] Mismatch disables Finish Setup
- [ ] Successful setup initializes keys and opens Vault
- [ ] Failure does not mark onboarding complete
- [ ] Biometric wrapper configured only when enabled

## Rough implementation plan

1. Build validation and form
2. Invoke spec 01 crypto initialization off UI thread: generate salt, derive PBKDF2 KEK, generate independent VEK and persist authenticated wrappers and KDF metadata; clear temporary secrets
3. Persist completion atomically or recover safely
4. Test restart and partial failure

## Open decisions

If biometric binding fails after master setup, propose explicit password-only continuation rather than silent downgrade.
