package com.gk.apps.passwordmanager.ui.masterpasswordlogin

sealed interface MasterPasswordLoginEvent {
    data class OnPasswordChanged(val password: String) : MasterPasswordLoginEvent
    object OnTogglePasswordVisibility : MasterPasswordLoginEvent
    object OnUnlockClicked : MasterPasswordLoginEvent
}
