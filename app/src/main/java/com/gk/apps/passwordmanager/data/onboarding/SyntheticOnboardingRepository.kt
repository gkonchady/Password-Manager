package com.gk.apps.passwordmanager.data.onboarding

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SyntheticOnboardingRepository(
    context: Context? = null,
    initialCompleted: Boolean = false,
) : OnboardingRepository {

    private val sharedPrefs = context?.getSharedPreferences("onboarding_storage", Context.MODE_PRIVATE)

    private val _isOnboardingCompleted = MutableStateFlow(
        sharedPrefs?.getBoolean("is_onboarding_completed", initialCompleted) ?: initialCompleted
    )
    override val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()

    override fun setOnboardingCompleted(completed: Boolean) {
        _isOnboardingCompleted.value = completed
        sharedPrefs?.edit()?.putBoolean("is_onboarding_completed", completed)?.apply()
    }
}
