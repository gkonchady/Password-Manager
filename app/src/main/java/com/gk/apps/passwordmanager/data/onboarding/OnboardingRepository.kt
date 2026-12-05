package com.gk.apps.passwordmanager.data.onboarding

import kotlinx.coroutines.flow.StateFlow

interface OnboardingRepository {
    val isOnboardingCompleted: StateFlow<Boolean>
    fun setOnboardingCompleted(completed: Boolean)
}
