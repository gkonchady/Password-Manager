package com.gk.apps.passwordmanager.data.onboarding

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SyntheticOnboardingRepository(
    initialCompleted: Boolean = false,
) : OnboardingRepository {

    private val _isOnboardingCompleted = MutableStateFlow(initialCompleted)
    override val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()

    override fun setOnboardingCompleted(completed: Boolean) {
        _isOnboardingCompleted.value = completed
    }
}
