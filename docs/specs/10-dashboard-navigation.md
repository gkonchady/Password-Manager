# 10 — Dashboard navigation

## Intent

Provide three authenticated navigation destinations.

## Background

Vault default; Add to Vault and Import are sibling tabs.

## Dependencies

[03](03-session-lock.md), [08](08-biometric-login.md), [09](09-master-password-login.md)

## Requirements

### FR-006: Dashboard Navigation

Following successful authentication, the application shall display the dashboard with three bottom navigation tabs.

| Tab | Icon | Functionality |
|---|---|---|
| Vault | Lock | View and search saved credentials |
| Add to Vault | Plus | Create a new credential |
| Import | Upload | Import credentials from a CSV file |

Requirements:

- Vault shall be the default selected tab.
- The selected tab shall be visually highlighted.
- Navigation shall be consistent across the three primary dashboard screens.
- Switching tabs shall not require reauthentication while the vault remains unlocked.
- Unsaved changes shall not be silently discarded when switching tabs.
- Kick the user out after 15 minutes of inactivity or app in background

## UI and state management

Material 3 bottom bar with lock, plus, upload icons; selected state; full-screen details outside tab bar. Unsaved-change guard for tab changes.

## Security considerations

Every destination gated by session; no reauth while unlocked; auto-lock owned by spec 03.

## Out of scope

Settings, favorites, additional tabs.

## Acceptance criteria

- [ ] Successful unlock defaults to Vault
- [ ] All three tabs selectable and highlighted
- [ ] Unsaved form cannot be silently discarded
- [ ] Locked deep link cannot open protected screen

## Rough implementation plan

1. Implement authenticated graph and tab shell
2. Connect dirty-state guard
3. Wire destination placeholders then features
4. Test back and lock transitions
