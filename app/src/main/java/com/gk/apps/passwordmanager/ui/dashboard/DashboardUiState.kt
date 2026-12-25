package com.gk.apps.passwordmanager.ui.dashboard

data class DashboardUiState(
    val selectedTab: DashboardTab = DashboardTab.VAULT,
    val isSessionUnlocked: Boolean = true,
    val isCurrentTabDirty: Boolean = false,
    val pendingTabSwitch: DashboardTab? = null
)
