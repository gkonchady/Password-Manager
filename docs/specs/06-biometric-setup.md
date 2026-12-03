# 06 — Biometric setup

## Intent

Capture biometric preference before master password setup.

## Background

Step one of security setup; final enrollment occurs after vault key creation.

## Dependencies

[01](01-crypto-key-management.md), [05](05-welcome.md)

## Requirements

### FR-002: Biometric Setup

Display the first step of the security setup process.

The screen shall include:

- Security setup progress indicator.
- Fingerprint icon.
- Description of biometric authentication.
- Enable Biometric Login toggle.
- Continue button.

Functional requirements:

- Detect whether the device supports strong biometric authentication.
- Determine whether biometric credentials are enrolled on the device.
- Use Android's native BiometricPrompt API.
- Allow the user to configure biometric login.
- Display appropriate feedback if biometric authentication is unavailable or unsuccessful.
- Allow the user to continue with master password authentication if biometrics are unavailable.
- Persist the biometric preference securely.

Biometric setup shall not be considered complete until the master password and associated vault encryption keys have been successfully configured.

## UI and state management

Progress indicator, fingerprint, toggle, Continue; available/unavailable/not enrolled/error states. Use native prompt; preference provisional until setup completes.

## Security considerations

Use strong biometrics; never treat a preliminary prompt as vault unlock.

## Out of scope

Custom fingerprint UI authentication, device PIN fallback.

## Acceptance criteria

- [ ] Supported enrolled device can opt in
- [ ] Unavailable or failed biometric shows feedback and allows password-only continuation
- [ ] Continue opens master password setup
- [ ] Onboarding not marked complete prematurely

## Rough implementation plan

1. Check BiometricManager capability
2. Build step UI and preference state
3. Integrate native prompt and pass preference to setup
4. Test unsupported and cancellation paths
