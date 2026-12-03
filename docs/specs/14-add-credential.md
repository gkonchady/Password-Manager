# 14 — Add to Vault

## Intent

Create a new encrypted credential.

## Background

Reuse credential form with empty initial values.

## Dependencies

[02](02-encrypted-storage.md), [04](04-screen-clipboard-privacy.md), [10](10-dashboard-navigation.md)

## Requirements

### FR-016: Add Credential Screen

Selecting the Add to Vault tab shall display a form for creating a new credential.

The layout shall be consistent with the Edit Vault Entry screen.

The screen shall include:

- Add to Vault title.
- Name text field.
- Username text field.
- Password text field.
- Password Show/Hide icon.
- Password Generator icon.
- Save to Vault button.
- Bottom navigation bar.

| Field | Required | Default value |
|---|---|---|
| Name | Yes | Empty |
| Username | Yes | Empty |
| Password | Yes | Empty |

The Save to Vault button shall remain disabled until all required fields contain valid values.

### FR-017: Save to Vault

Tapping Save to Vault shall:

1. Validate the entered values.
2. Generate a unique credential identifier.
3. Encrypt the credential.
4. Persist the encrypted credential.
5. Display a success confirmation.
6. Clear the form.
7. Navigate to the Vault tab.

The newly created credential shall be immediately available through Vault Search.

If saving fails, retain the entered values while the vault remains unlocked and allow the user to retry.

## UI and state management

Name, Username, Password, eye, generator icon, Save to Vault, bottom bar; empty, invalid, ready, saving, error. Guard dirty tab changes.

## Security considerations

No plaintext drafts on disk; preserve exact password including whitespace; encrypt before write.

## Out of scope

Cloud sync, delete, additional fields.

## Acceptance criteria

- [ ] Empty form cannot save
- [ ] All required values enable save
- [ ] Generator selection preserves name and username
- [ ] Success creates UUID, clears form and returns to Vault
- [ ] New item immediately searchable
- [ ] Failure retains draft while unlocked
- [ ] Double tap cannot create duplicate submission

## Rough implementation plan

1. Reuse form component
2. Implement validation and create use case
3. Wire generator contract
4. Handle save, tab guard and tests

## Open decisions

Validation beyond required values unspecified; propose nonblank name/username, nonempty password, no password trimming or email-only rule.
