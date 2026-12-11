package com.gk.apps.passwordmanager.ui.masterpasswordlogin

sealed interface MasterPasswordLoginSideEffect {
    object NavigateToVaultDashboard : MasterPasswordLoginSideEffect
    data class ShowError(val message: String) : MasterPasswordLoginSideEffect
}
