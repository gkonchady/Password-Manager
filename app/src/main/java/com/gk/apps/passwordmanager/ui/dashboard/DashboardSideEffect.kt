package com.gk.apps.passwordmanager.ui.dashboard

sealed interface DashboardSideEffect {
    object NavigateToLogin : DashboardSideEffect
    data class NavigateToCredentialDetails(val credentialId: String) : DashboardSideEffect
    data class ShowSnackbar(val message: String) : DashboardSideEffect
    data class CopyToClipboard(val text: String) : DashboardSideEffect
}
