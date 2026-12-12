package com.gk.apps.passwordmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.BiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepository
import com.gk.apps.passwordmanager.session.SessionManager
import com.gk.apps.passwordmanager.ui.navigation.AppNavigation
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var onboardingRepository: OnboardingRepository

    @Inject
    lateinit var biometricHardwareHelper: BiometricHardwareHelper

    @Inject
    lateinit var biometricPreferenceRepository: BiometricPreferenceRepository

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PasswordManagerTheme {
                AppNavigation(
                    onboardingRepository = onboardingRepository,
                    biometricHardwareHelper = biometricHardwareHelper,
                    biometricPreferenceRepository = biometricPreferenceRepository
                )
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        if (::sessionManager.isInitialized) {
            sessionManager.onUserActivity()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::sessionManager.isInitialized) {
            sessionManager.onAppBackgrounded()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::sessionManager.isInitialized) {
            sessionManager.onAppResumed()
        }
    }
}
