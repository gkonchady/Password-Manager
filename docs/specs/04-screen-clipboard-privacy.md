# 04 — Screen, clipboard and logging protection

## Intent

Apply consistent privacy controls across all features.

## Background

Shared security behavior for authentication, vault and import.

## Requirements

### NFR-004: Screen and Clipboard Protection

- Prevent screenshots and screen recording of sensitive screens using Android's secure window controls.
- Prevent sensitive content from appearing in the recent applications preview.
- Mark password clipboard content as sensitive.
- Clear copied passwords after a proposed default interval of 30 seconds, where supported.
- Never expose passwords through notifications.

### NFR-005: Logging and Privacy

The following information shall never appear in application logs, analytics, crash reports or monitoring systems:

- Master passwords.
- Saved passwords.
- Usernames.
- Decrypted credential records.
- Encryption keys.
- Generated passwords.
- CSV file contents.

## UI and state management

Proposed secure window flag, sensitive clipboard helper and redacted error mapper; 30-second default clipboard timeout.

## Security considerations

Clear clipboard only if still owned by app where feasible; OS restrictions mean best effort. No secrets in logs, crash reports, notifications, previews, keyboard suggestions or saved state.

## Out of scope

Guaranteeing protection against compromised OS or external cameras.

## Acceptance criteria

- [ ] Sensitive screens blocked from normal screenshots and recents previews on supported devices
- [ ] Copy feedback contains no value
- [ ] Clipboard marked sensitive and cleared where supported without overwriting newer user content
- [ ] Synthetic secrets absent from logs and crash payloads

## Rough implementation plan

1. Implement secure window policy
2. Implement clipboard helper with platform checks
3. Audit logging and state persistence
4. Run device privacy tests

## Open decisions

Confirm supported Android versions and clipboard behavior; configurable interval does not imply settings UI.
