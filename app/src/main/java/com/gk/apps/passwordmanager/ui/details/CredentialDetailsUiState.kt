package com.gk.apps.passwordmanager.ui.details

import com.gk.apps.passwordmanager.data.credential.Credential

data class CredentialDetailsUiState(
    val credentialId: String = "",
    val initialCredential: Credential? = null,
    val editName: String = "",
    val editUsername: String = "",
    val editPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val hasUnsavedChangesDialog: Boolean = false,
    val hasDeleteConfirmationDialog: Boolean = false,
    val errorMessage: String? = null
) {
    val isDirty: Boolean
        get() = isEditMode && initialCredential != null && (
                editName != initialCredential.name ||
                        editUsername != initialCredential.username ||
                        editPassword != initialCredential.password
                )

    val isValid: Boolean
        get() = editName.isNotBlank() && editUsername.isNotBlank() && editPassword.isNotEmpty()
}
