package com.gk.apps.passwordmanager.ui.details

sealed interface CredentialDetailsSideEffect {
    object NavigateBack : CredentialDetailsSideEffect
    data class NavigateBackWithSnackbar(val message: String) : CredentialDetailsSideEffect
    data class CopyToClipboard(val text: String, val label: String) : CredentialDetailsSideEffect
    data class ShowSnackbar(val message: String) : CredentialDetailsSideEffect
}
