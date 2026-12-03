# 15 — Password generator

## Intent

Generate secure passwords locally for Add to Vault.

## Background

Revised source retains length defaults/range but omits slider from screen component list.

## Dependencies

[04](04-screen-clipboard-privacy.md), [14](14-add-credential.md)

## Requirements

### FR-018: Generate Password

Tapping the Password Generator icon in the Add to Vault screen shall open a modal or bottom sheet.

The password generator shall include:

- Generated password preview.
- Copy password icon.
- Uppercase letters toggle.
- Lowercase letters toggle.
- Numbers toggle.
- Symbols toggle.
- Regenerate password action.
- Use Password button.
- Close button.

### FR-019: Password Generator Configuration

Proposed default configuration:

| Setting | Default |
|---|---|
| Password length | 16 characters |
| Minimum length | 8 characters |
| Maximum length | 64 characters |
| Uppercase letters | Enabled |
| Lowercase letters | Enabled |
| Numbers | Enabled |
| Symbols | Enabled |

Requirements:

- Use a cryptographically secure random number generator.
- Ensure generated passwords satisfy the selected character requirements.
- Require at least one character category to be enabled.
- Generate a new password when configuration changes.
- Allow users to regenerate a password without changing configuration.
- Do not transmit generated passwords to external services.

### FR-020: Use Generated Password

Tapping Use Password shall:

- Populate the Password field in the Add to Vault screen.
- Close the password generator.
- Retain previously entered Name and Username values.
- Mask the generated password by default.
- Allow the user to manually modify the generated password.

Generating a password shall not automatically create a vault entry.

## UI and state management

Modal/bottom sheet; preview, copy, category toggles, regenerate, Use Password, Close. Proposed length control 8–64 pending confirmation.

## Security considerations

Use SecureRandom with unbiased sampling and ensure each enabled category represented; no network; clear preview on close/lock.

## Out of scope

TOTP, passphrases, automatic saving, edit-screen generator.

## Acceptance criteria

- [ ] Default length 16 and all categories enabled
- [ ] Length boundaries 8 and 64 supported if control approved
- [ ] Only selected categories appear and each enabled category represented
- [ ] Cannot disable last category
- [ ] Configuration change and regenerate invoke fresh generation
- [ ] Use Password populates masked field without saving
- [ ] Close leaves form unchanged

## Rough implementation plan

1. Implement pure generator and category validation
2. Build modal and controls
3. Connect copy and result callback
4. Test lengths, categories and form integration
