package com.gk.apps.passwordmanager.ui.details

sealed interface CredentialDetailsEvent {
    data class LoadCredential(val credentialId: String) : CredentialDetailsEvent
    data class UpdateName(val name: String) : CredentialDetailsEvent
    data class UpdateUsername(val username: String) : CredentialDetailsEvent
    data class UpdatePassword(val password: String) : CredentialDetailsEvent
    object TogglePasswordVisibility : CredentialDetailsEvent
    object ToggleEditMode : CredentialDetailsEvent
    object SaveCredential : CredentialDetailsEvent
    object ClickDeleteCredential : CredentialDetailsEvent
    object ConfirmDeleteCredential : CredentialDetailsEvent
    object DismissDeleteDialog : CredentialDetailsEvent
    object CopyName : CredentialDetailsEvent
    object CopyUsername : CredentialDetailsEvent
    object CopyPassword : CredentialDetailsEvent
    object OnBackClicked : CredentialDetailsEvent
    object ConfirmDiscardChanges : CredentialDetailsEvent
    object DismissDiscardDialog : CredentialDetailsEvent
}
