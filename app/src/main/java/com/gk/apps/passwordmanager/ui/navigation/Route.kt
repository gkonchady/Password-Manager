package com.gk.apps.passwordmanager.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    object Welcome : Route

    @Serializable
    object BiometricSetup : Route

    @Serializable
    object MasterPasswordSetup : Route

    @Serializable
    object BiometricLogin : Route

    @Serializable
    object MasterPasswordLogin : Route

    @Serializable
    object VaultDashboard : Route

    @Serializable
    data class CredentialDetails(val credentialId: String) : Route
}