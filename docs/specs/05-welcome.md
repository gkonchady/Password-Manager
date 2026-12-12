# 05 — Welcome screen

## Intent

Introduce app and start onboarding.

## Background

Shown only before successful setup.

## Requirements

### FR-001: Welcome Screen

When the application is launched for the first time, display a welcome screen introducing the password manager.

The screen shall include:

- Application logo.
- Application name.
- Brief description of the application.
- Biometric login information.
- Encrypted vault information.
- **Get Started** button.

Tapping **Get Started** shall initiate the security setup process.

## UI and state management

Logo, name, description, biometric and encrypted vault information; Get Started routes to biometric setup. No bottom navigation.

## Acceptance criteria

- [ ] Fresh install shows welcome
- [ ] Get Started opens biometric setup
- [ ] Completed onboarding bypasses welcome and persists state to storage
- [ ] App restart with completed onboarding redirects to Login screen
- [ ] No bottom navigation

## Rough implementation plan

1. Build composable
2. Wire onboarding route
3. Test fresh and completed states
