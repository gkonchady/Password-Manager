package com.gk.apps.passwordmanager.ui.dashboard

sealed interface DashboardSideEffect {
    object NavigateToLogin : DashboardSideEffect
}
