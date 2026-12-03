# 03 — Session lifecycle and auto-lock

## Intent

Centralize unlock state and automatic locking.

## Background

FR-006 also specifies 15 minutes of inactivity or app in background.

## Requirements

### NFR-003: Application Auto-Lock

The application shall automatically lock:

- When the device is locked.
- When the application moves to the background beyond the configured grace period.
- After a configurable period of inactivity.
- When the user explicitly locks the application.

The proposed default inactivity timeout is 15 minutes.

Once locked, require biometric or master password authentication before allowing access to any vault data.

## UI and state management

Locked, unlocking, unlocked; proposed monotonic clock and lifecycle observer. Default inactivity 15 minutes; background grace provisionally 15 minutes pending confirmation. Device lock and explicit lock immediate. Clear protected back stack on lock.

## Security considerations

Discard plaintext drafts and search state on lock; cancel or safely finish atomic writes without exposing data after lock. No secrets in saved state; process restart locked.

## Out of scope

Settings screen, account logout, cloud sessions.

## Acceptance criteria

- [ ] 15 minutes inactivity locks vault
- [ ] Device lock and explicit lock require reauthentication
- [ ] Background threshold enforced on resume even if process suspended
- [ ] Protected routes inaccessible while locked
- [ ] Late async results cannot repopulate locked UI

## Rough implementation plan

1. Implement session controller and injectable clock
2. Wire lifecycle and device lock events
3. Gate repository and navigation
4. Test timeout, process death and races

## Open decisions

FR-006 background wording versus NFR-003 grace period: confirm whether immediate or 15 minutes. Explicit lock entry point and timeout configuration UI unspecified; propose dashboard lock action and internal configuration, no settings screen.
