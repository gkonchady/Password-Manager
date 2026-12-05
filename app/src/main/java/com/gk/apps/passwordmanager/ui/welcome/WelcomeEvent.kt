package com.gk.apps.passwordmanager.ui.welcome

sealed interface WelcomeEvent {
    data object OnGetStartedClicked : WelcomeEvent
}
