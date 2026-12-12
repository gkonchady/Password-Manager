package com.gk.apps.passwordmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.gk.apps.passwordmanager.crypto.NativeCryptoManager
import com.gk.apps.passwordmanager.data.biometric.AndroidBiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.onboarding.SyntheticOnboardingRepository
import com.gk.apps.passwordmanager.data.vault.SyntheticVaultRepository
import com.gk.apps.passwordmanager.session.DefaultSessionManager
import com.gk.apps.passwordmanager.ui.navigation.AppNavigation
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme

class MainActivity : FragmentActivity() {

    private lateinit var onboardingRepository: SyntheticOnboardingRepository
    private lateinit var vaultRepository: SyntheticVaultRepository
    private val biometricPreferenceRepository = SyntheticBiometricPreferenceRepository(initialEnabled = true)
    private val cryptoManager = NativeCryptoManager()
    private val sessionManager = DefaultSessionManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        onboardingRepository = SyntheticOnboardingRepository(context = applicationContext, initialCompleted = false)
        vaultRepository = SyntheticVaultRepository(context = applicationContext, sessionManager = sessionManager)
        val biometricHardwareHelper = AndroidBiometricHardwareHelper(applicationContext)

        setContent {
            PasswordManagerTheme {
                AppNavigation(
                    onboardingRepository = onboardingRepository,
                    biometricHardwareHelper = biometricHardwareHelper,
                    biometricPreferenceRepository = biometricPreferenceRepository,
                    cryptoManager = cryptoManager,
                    vaultRepository = vaultRepository
                )
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        sessionManager.onUserActivity()
    }

    override fun onPause() {
        super.onPause()
        sessionManager.onAppBackgrounded()
    }

    override fun onResume() {
        super.onResume()
        sessionManager.onAppResumed()
    }
}
