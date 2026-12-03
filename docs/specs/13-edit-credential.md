# 13 — Edit credential

## Intent

Modify existing credentials without losing data.

## Background

Reuse details form; edit is a mode, not a separate duplicate implementation.

## Dependencies

[02](02-encrypted-storage.md), [12](12-vault-details.md)

## Requirements

### FR-013: Edit Credential

Tapping the Edit button shall switch the credential details screen into edit mode.

Requirements:

- Enable editing of the Name field.
- Enable editing of the Username field.
- Enable editing of the Password field.
- Retain existing values in all fields.
- Maintain password masking and visibility controls.
- Track changes against the original credential values.
- Change the bottom button title from Edit to Save when any field value changes.
- Prevent saving when validation fails.
- Prevent unnecessary updates when no values have changed.

### FR-014: Save Credential Changes

Tapping Save shall:

1. Validate all required fields.
2. Encrypt the updated credential.
3. Persist the updated credential.
4. Return the screen to read-only mode.
5. Restore the Edit button.
6. Display a success confirmation.

If saving fails:

- Display an appropriate error message.
- Preserve the user's changes while the vault remains unlocked.
- Allow the user to retry.
- Do not display a false success confirmation.

### FR-015: Unsaved Changes

If the user attempts to navigate away from the edit screen with unsaved changes, display a confirmation dialog.

Available actions:

- Discard Changes.
- Continue Editing.

Unsaved plaintext changes shall not be persisted to unencrypted storage.

## UI and state management

Read, editing-clean, editing-dirty, saving, error. Proposed clean edit shows disabled Edit label until dirty; dirty valid shows Save. Reverting changes returns clean. Back prompts Discard Changes / Continue Editing.

## Security considerations

Keep draft in unlocked memory only; validate all required fields; no plaintext persistence; lock overrides discard dialog.

## Out of scope

Delete, password generator in edit

## Acceptance criteria

- [ ] Edit enables all fields with existing values
- [ ] Any changed field switches button to Save
- [ ] Reverting all fields prevents write
- [ ] Invalid fields disable Save
- [ ] Successful update preserves ID and returns read-only with Edit
- [ ] Failure retains draft while unlocked
- [ ] Back with dirty draft prompts; discard leaves original unchanged

## Rough implementation plan

1. Implement form state and dirty comparison
2. Connect repository update
3. Handle saving and errors
4. Add navigation guard and tests

## Open decisions

Confirm clean-edit button behavior; proposed disabled Edit until a change, back exits clean edit.
