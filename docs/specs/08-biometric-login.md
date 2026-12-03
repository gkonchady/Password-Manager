# 08 — Biometric login

## Intent

Unlock returning users with strong biometrics.

## Background

Default returning route when biometric preference enabled.

## Dependencies

[03](03-session-lock.md), [07](07-master-password-setup.md)

## Requirements

### FR-004: Biometric Login

Returning users who have enabled biometric authentication shall default to the biometric login screen.

The screen shall include:

- Application logo and name.
- Fingerprint icon.
- Biometric authentication instructions.
- Use Master Password Instead option.

Functional requirements:

- Automatically initiate the native biometric authentication prompt when the application requires unlocking.
- Navigate to the Vault Dashboard upon successful authentication and vault decryption.
- If biometric authentication fails, is cancelled, becomes unavailable or is locked out, navigate to the Master Password Login screen.
- Do not expose vault data before successful authentication.

## UI and state management

Auto-launch native prompt once per unlock attempt; logo, fingerprint, instructions, Use Master Password Instead. Success only after key unwrap.

## Security considerations

Use CryptoObject or equivalent authenticated Keystore operation; ignore stale callbacks after cancellation.

## Out of scope

Device PIN as vault fallback, repeated automatic prompts.

## Acceptance criteria

- [ ] Successful biometric key unwrap opens Vault
- [ ] Failure, cancellation, lockout or unavailable routes to master password
- [ ] Manual fallback works
- [ ] Successful prompt with failed unwrap never opens Vault

## Rough implementation plan

1. Build screen and prompt coordinator
2. Bind prompt to key operation
3. Route all terminal outcomes
4. Test callbacks and invalidated keys

## Open decisions

Source says failure falls back; propose cancel prompt on first non-match rather than allowing native retry loop.
