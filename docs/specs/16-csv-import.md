# 16 — CSV import

## Intent

Import credentials locally and atomically.

## Background

Revised source removes duplicate policy; FR-026 now CSV Security.

## Dependencies

[02](02-encrypted-storage.md), [03](03-session-lock.md), [04](04-screen-clipboard-privacy.md), [10](10-dashboard-navigation.md)

## Requirements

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

## UI and state management

Idle, picker, importing, success(count), failure(reason). Native document picker; cancel returns idle; spinner and disabled button while processing; mutually exclusive dismissible results.

## Security considerations

Read selected URI locally using robust CSV parser; no persistent plaintext staging; validate entire file then encrypt and commit transaction. Lock cancels pre-commit work or safely resolves atomic transaction; no stale UI. Warn original CSV plaintext.

## Out of scope

Additional formats, duplicate detection/overwrite, cloud upload.

## Acceptance criteria

- [ ] Valid UTF-8 CSV imports correct count
- [ ] Quoted commas, escaped quotes and special characters preserved
- [ ] Extra columns ignored
- [ ] Missing header/value or malformed row rejects entire file
- [ ] Injected DB failure rolls back all rows
- [ ] Spinner and disabled button prevent concurrent imports
- [ ] Success refreshes Vault; failure supports retry
- [ ] Picker cancellation does not report failure
- [ ] No CSV content in logs or temporary plaintext files

## Rough implementation plan

1. Implement picker and parser
2. Define validation and bounded input handling
3. Implement transactional encrypted batch
4. Build import state machine and messages
5. Test fixtures, rollback, lock and cancellation

## Open decisions

Confirm duplicate handling (no skip/overwrite policy in revised source), header case/order, empty file behavior, file size/row limits. Proposed append with new UUIDs only after approval; never overwrite silently.
