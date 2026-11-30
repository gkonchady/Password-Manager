## Application Navigation

The application shall support the following screens and components:

| Screen | Purpose |
|---|---|
| Welcome Screen | Introduce the application |
| Biometric Setup | Configure biometric authentication |
| Master Password Setup | Create and confirm a master password |
| Biometric Login | Authenticate returning users |
| Master Password Login | Fallback authentication |
| Vault Dashboard | Browse and search saved credentials |
| Vault Details | View an existing credential |
| Edit Vault Entry | Modify an existing credential |
| Add to Vault | Create a new credential |
| Password Generator | Generate a secure password |
| Import | Import credentials from a CSV file |

## Onboarding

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

### FR-003: Master Password Setup

Display the second step of the security setup process.

The screen shall include:

- Master Password text field.
- Confirm Master Password text field.
- Show/Hide password icons.
- Password requirements.
- Finish Setup button.

Validation requirements:

- Master password must contain at least 12 characters.
- Encourage long, strong and unique passphrases.
- Both password fields must match.
- Password fields must be masked by default.
- Finish Setup shall remain disabled until all validation requirements are satisfied.

Upon successful setup:

- Generate and securely configure the vault encryption keys.
- Configure biometric-protected vault access, if enabled.
- Mark onboarding as complete.
- Navigate the user to the Vault Dashboard.

The master password shall never be stored or transmitted in plaintext.

## Returning User Authentication

### FR-004: Biometric Login

Returning users who have enabled biometric authentication shall default to the biometric login screen.

The screen shall include:

- Application logo and name.
- Fingerprint icon.
- Biometric authentication instructions.
- Use Master Password Instead option.

Functional requirements:

- Automatically initiate the native biometric authentication prompt when the application requires unlocking.
- Navigate to the Vault Dashboard upon successful authentication and vault decryption.
- If biometric authentication fails, is cancelled, becomes unavailable or is locked out, navigate to the Master Password Login screen.
- Do not expose vault data before successful authentication.

### FR-005: Master Password Login

The master password login screen shall serve as the fallback authentication mechanism.

The screen shall include:

- Application logo.
- Master Password text field.
- Show/Hide password icon.
- Unlock button.
- Biometric failure message, where applicable.

Functional requirements:

- Validate the entered master password locally through authenticated vault key decryption.
- Navigate to the Vault Dashboard upon successful authentication.
- Display an error message if the password is incorrect.
- Apply progressive delays to repeated unsuccessful attempts.
- Never log or transmit the master password.
- Keep the vault locked until authentication succeeds.

## Dashboard and Bottom Navigation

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

## Vault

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

## Vault Details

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

## Edit Vault Entry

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

## Add to Vault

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

## Password Generator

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

##  CSV Import

### FR-021: Import Screen

Selecting the Import tab shall display the CSV Import screen.

The screen shall include:

- Import title.
- File import icon.
- Description of CSV import functionality.
- Import CSV button.
- Bottom navigation bar.

Tapping Import CSV shall launch the Android native document picker.

### FR-022: Supported CSV Format

The initial release shall support the following CSV columns:

| Column | Required | Description |
|---|---|---|
| name | Yes | Credential name |
| username | Yes | Login username or email |
| password | Yes | Login password |

Example:

```csv
name,username,password
Example Account,user@example.com,ExamplePassword
Demo Account,demo@example.com,DemoPassword
```

Requirements:

- Support UTF-8 encoded CSV files.
- Support standard quoted CSV fields.
- Support passwords containing commas, quotation marks and special characters.
- Validate required column headers.
- Validate required values.
- Ignore unsupported additional columns.
- Reject unsupported or malformed files.
- Parse the CSV locally on the device.
- Never upload the original CSV file to the backend.

### FR-023: Import Processing

After a valid CSV file is selected:

- Display a loading spinner.
- Display an Importing message.
- Disable the Import CSV button.
- Prevent duplicate import submissions.
- Validate the complete file before committing credentials.
- Encrypt each valid credential before persistence.
- Commit the import as a single local database transaction.

### FR-024: Import Success

Upon successful import, display a success notification.

Example:

**Import successful**

12 entries were added to your vault.

Requirements:

- Display the number of successfully imported credentials.
- Remove the loading spinner.
- Re-enable the Import CSV button.
- Make imported credentials immediately available in the Vault.
- Allow the user to dismiss the notification.

### FR-025: Import Failure

If the import fails, display an error notification.

Example:

**Import failed**

The file could not be processed. Check the format and try again.

Requirements:

- Remove the loading spinner.
- Re-enable the Import CSV button.
- Provide a meaningful error reason without exposing credential values.
- Allow the user to retry.
- Roll back the local import transaction if processing fails.
- Do not leave partially imported credentials in the vault.

Import success and failure notifications shall represent mutually exclusive states for an individual import operation.

### FR-026: CSV Security

- Process CSV content locally.
- Avoid creating persistent plaintext copies of imported files.
- Remove application-created temporary files after processing.
- Do not include CSV content in logs or crash reports.
- Inform users that their original CSV file may contain unencrypted passwords and should be securely removed when no longer needed.

## Data Model

### Credential Entity

| Field | Type | Description |
|---|---|---|
| id | UUID | Unique credential identifier |
| name | String | Credential name |
| username | String | Login username |
| password | String | Login password |
| createdAt | Timestamp | Creation date |
| updatedAt | Timestamp | Last modification date |

Name, username and password represent the logical data model available only within the unlocked application.

The persistent storage model shall contain encrypted credential data rather than plaintext field values.

## Security Requirements

### NFR-001: Data Encryption

- Encrypt all sensitive credential data on the client before persistence.
- Use authenticated encryption such as AES-256-GCM.
- Use Argon2id for master password-based key derivation.
- Generate unique random vault encryption keys.
- Use unique encryption nonces.
- Use established, reviewed cryptographic libraries.
- Do not implement custom cryptographic algorithms.
- Ensure cloud storage providers cannot decrypt stored vault credentials.

### NFR-002: Secure Key Management

- Use Android Keystore for device-protected cryptographic keys.
- Use biometric authentication to authorize cryptographic key access.
- Never store plaintext master passwords.
- Never store unprotected vault encryption keys in SharedPreferences, DataStore or the local database.
- Invalidate biometric-protected access when required by biometric enrollment or device security changes.
- Require master password authentication when biometric-protected access becomes unavailable.

### NFR-003: Application Auto-Lock

The application shall automatically lock:

- When the device is locked.
- When the application moves to the background beyond the configured grace period.
- After a configurable period of inactivity.
- When the user explicitly locks the application.

The proposed default inactivity timeout is 15 minutes.

Once locked, require biometric or master password authentication before allowing access to any vault data.

### NFR-004: Screen and Clipboard Protection

- Prevent screenshots and screen recording of sensitive screens using Android's secure window controls.
- Prevent sensitive content from appearing in the recent applications preview.
- Mark password clipboard content as sensitive.
- Clear copied passwords after a proposed default interval of 30 seconds, where supported.
- Never expose passwords through notifications.

### NFR-005: Logging and Privacy

The following information shall never appear in application logs, analytics, crash reports or monitoring systems:

- Master passwords.
- Saved passwords.
- Usernames.
- Decrypted credential records.
- Encryption keys.
- Generated passwords.
- CSV file contents.


## User Interface Requirements

The generated mockups shall serve as the primary visual reference.

Design requirements:

- Android Material 3 design conventions.
- Dark navy and graphite background surfaces.
- Purple or lavender primary accent color.
- Rounded text fields and buttons.
- Consistent typography.
- Consistent spacing and padding.
- Minimal visual clutter.
- Clear selected and unselected navigation states.
- Consistent loading indicators.
- Green success notifications.
- Red error notifications.
- Accessible text contrast and touch target sizes.
- Support Android system back navigation.
- Ensure forms remain usable when the keyboard is displayed.

The onboarding and authentication screens shall not display the bottom navigation bar.

The Vault Details and Edit screens shall use full-screen navigation with a back button.

### Future Enhancements

- Favorites and recent credentials.
- Settings screen.
- Shared vault between users.
- Delete credentials.
- Additional credential types.
- Website URL field.
- Secure notes.
- Android system-wide autofill.
- iOS application.
- Progressive Web App.
- Browser extension.
- Additional CSV formats.
- Password health and duplicate password detection.
- TOTP authentication code generator.
- Passkey management.