package com.gk.apps.passwordmanager.ui.dashboard

import com.gk.apps.passwordmanager.data.credential.Credential

data class DashboardUiState(
    val selectedTab: DashboardTab = DashboardTab.VAULT,
    val isSessionUnlocked: Boolean = true,
    val isCurrentTabDirty: Boolean = false,
    val pendingTabSwitch: DashboardTab? = null,
    val searchQuery: String = "",
    val credentials: List<Credential> = emptyList(),
    val isEmptyVault: Boolean = false,
    val isNoMatch: Boolean = false
)
