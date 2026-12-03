# 11 — Vault dashboard and search

## Intent

Browse and filter credentials locally.

## Background

Search by name only, not username or password.

## Dependencies

[02](02-encrypted-storage.md), [10](10-dashboard-navigation.md)

## Requirements

### FR-007: Vault Dashboard

The Vault screen shall display all credentials accessible to the authenticated user.

The screen shall include:

- Vault title.
- Search bar at the top.
- List of saved credentials.
- Bottom navigation bar.

Each credential list item shall display:

- Credential name.
- Username.
- Navigation chevron.

Passwords shall never be displayed in the list view.

### FR-008: Vault Search

The search bar shall allow users to search saved credentials by name.

Functional requirements:

- Search results shall update dynamically as the user types.
- Search shall support partial keyword matching.
- Search shall be case-insensitive.
- Multiple matching results shall be displayed.
- No separate search submission action shall be required.
- Display a clear search icon when text is entered.
- Clearing the search shall restore the complete vault list.
- Display a No Matching Results message when no credentials match.
- Search shall be performed locally on unlocked vault data.
- Search keywords shall not be transmitted to external services.

Example:

Entering "goo" may return:

- Google
- Google Drive
- Google Photos

Tapping a search result shall open the corresponding Vault Details screen.

### FR-009: Empty Vault State

If no credentials exist, display an appropriate empty state.

The empty state shall provide options to:

- Add a new credential.
- Import credentials from a CSV file.

## UI and state management

Title, search, clear icon, list of name/username/chevron; empty vault distinct from no matches; select by UUID.

## Security considerations

Search unlocked memory only; no remote search or plaintext search index; clear state on lock.

## Acceptance criteria

- [ ] goo matches Google, Google Drive and Google Photos
- [ ] Case-insensitive substring works and updates as typed
- [ ] Clear restores list
- [ ] Empty vault links to Add and Import
- [ ] No match message distinct from empty vault
- [ ] Passwords never shown in list
- [ ] Selection opens correct UUID

## Rough implementation plan

1. Observe repository
2. Implement local filter and screen states
3. Wire details and empty actions
4. Test search, updates and lock

## Open decisions

Sort order unspecified; propose alphabetical by name with stable ID tie-breaker.
