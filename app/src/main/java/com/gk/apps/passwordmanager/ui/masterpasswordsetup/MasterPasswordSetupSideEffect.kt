package com.gk.apps.passwordmanager.ui.masterpasswordsetup

sealed interface MasterPasswordSetupSideEffect {
    object NavigateToVaultDashboard : MasterPasswordSetupSideEffect
    object NavigateBack : MasterPasswordSetupSideEffect
    data class ShowError(val message: String) : MasterPasswordSetupSideEffect
}
