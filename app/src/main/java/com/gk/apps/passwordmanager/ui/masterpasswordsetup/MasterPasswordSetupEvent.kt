package com.gk.apps.passwordmanager.ui.masterpasswordsetup

sealed interface MasterPasswordSetupEvent {
    data class OnPasswordChanged(val password: String) : MasterPasswordSetupEvent
    data class OnConfirmPasswordChanged(val confirmPassword: String) : MasterPasswordSetupEvent
    object OnTogglePasswordVisibility : MasterPasswordSetupEvent
    object OnToggleConfirmPasswordVisibility : MasterPasswordSetupEvent
    object OnFinishSetupClicked : MasterPasswordSetupEvent
    object OnBackClicked : MasterPasswordSetupEvent
}
