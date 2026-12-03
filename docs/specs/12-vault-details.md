# 12 — Vault details

## Intent

Read and copy one credential securely.

## Background

Full-screen destination with back navigation.

## Dependencies

[04](04-screen-clipboard-privacy.md), [11](11-vault-search.md)

## Requirements

### FR-010: View Credential

Tapping a credential from the Vault screen shall navigate to a full-screen credential details view.

The screen shall include:

- Back navigation button.
- Credential name in the top application bar.
- Name text field.
- Username text field.
- Password text field.
- Copy icons for each field.
- Show/Hide icon for the password field.
- Edit button positioned at the bottom.

All fields shall be read-only by default.

| Field | Read-only | Copy | Show/Hide |
|---|---|---|---|
| Name | Yes | Yes | No |
| Username | Yes | Yes | No |
| Password | Yes | Yes | Yes |

The password shall be masked by default every time the details screen is opened.

### FR-011: Copy Field Values

Users shall be able to copy individual field values using the corresponding copy icon.

Requirements:

- Copy the complete field value.
- Display a brief confirmation message such as "Copied to clipboard."
- Allow passwords to be copied without first revealing them.
- Mark copied passwords as sensitive clipboard content where supported.
- Clear copied passwords after a configurable interval, where supported by the operating system.
- Do not display the copied password in confirmation messages.

### FR-012: Password Visibility

Tapping the Show Password icon shall reveal the password.

Tapping the Hide Password icon shall mask the password again.

Password visibility shall reset when:

- Navigating away from the screen.
- Moving the application to the background.
- Locking the vault.
- Reopening the credential.

## UI and state management

Read-only name, username, password; copy each; eye toggle; Edit bottom action. No bottom bar. Missing record/error state proposed.

## Security considerations

Mask on entry, background, lock and exit; copy actual value without revealing; use shared clipboard helper.

## Out of scope

Editing persistence (spec 13), deletion, autofill.

## Acceptance criteria

- [ ] All fields initially read-only
- [ ] Password masked on every opening
- [ ] Each copy returns exact field value
- [ ] Password can be copied while masked
- [ ] Reveal resets on background and navigation
- [ ] Back returns to Vault; Edit enters edit mode

## Rough implementation plan

1. Build reusable credential form in read mode
2. Wire ID-based loading and copy
3. Add visibility lifecycle reset
4. Test read-only and privacy behavior
