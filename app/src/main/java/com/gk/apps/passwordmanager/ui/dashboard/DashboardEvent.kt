package com.gk.apps.passwordmanager.ui.dashboard

sealed interface DashboardEvent {
    data class SelectTab(val tab: DashboardTab) : DashboardEvent
    object ConfirmTabSwitch : DashboardEvent
    object DismissTabSwitchDialog : DashboardEvent
    data class SetTabDirty(val isDirty: Boolean) : DashboardEvent
    data class UpdateSearchQuery(val query: String) : DashboardEvent
    object ClearSearchQuery : DashboardEvent
    data class ClickCredential(val credentialId: String) : DashboardEvent
    object ClickAddCredential : DashboardEvent
    object ClickImportCredentials : DashboardEvent
    data class UpdateAddName(val name: String) : DashboardEvent
    data class UpdateAddUsername(val username: String) : DashboardEvent
    data class UpdateAddPassword(val password: String) : DashboardEvent
    object ToggleAddPasswordVisibility : DashboardEvent
    object SaveCredential : DashboardEvent
    object OpenPasswordGenerator : DashboardEvent
    object ClosePasswordGenerator : DashboardEvent
    data class OnGeneratedPasswordSelected(val password: String) : DashboardEvent
}
