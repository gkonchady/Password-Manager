# 17 — Delete credential

## Intent

Delete existing credentials.

## Background

Reuse details form; edit is a mode, not a separate duplicate implementation.

## Dependencies

[02](02-encrypted-storage.md), [12](12-vault-details.md)

## Requirements

### FR-017: Delete Credential

Tapping the Delete button shall switch the credential details screen into delete mode.

Requirements:

- Enable deletion of the credentials.
- Display error if deletion fails or success popup if deletion succeeds

### FR-018: Delete Credential Changes

Tapping Delete shall:

1. Display a confirmation popup before proceeding.
2. Delete the selected credential from the database if confirmed.
3. Display a success confirmation after deletion.
4. Navigate back to the Dashboard screen 

If Deletion fails:

- Display an appropriate error message.
- Allow the user to retry deletion.
- Do not display a false success confirmation.

## UI and state management

Back prompts Discard Changes / Continue Editing if in Edit Mode.

## Rough implementation plan

1. Implement form state and dirty comparison
2. Connect repository update
3. Handle saving and errors
