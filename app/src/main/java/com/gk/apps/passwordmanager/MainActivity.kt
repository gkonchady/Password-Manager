package com.gk.apps.passwordmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gk.apps.passwordmanager.data.onboarding.SyntheticOnboardingRepository
import com.gk.apps.passwordmanager.ui.navigation.AppNavigation
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme

class MainActivity : ComponentActivity() {

    private val onboardingRepository = SyntheticOnboardingRepository(initialCompleted = false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PasswordManagerTheme {
                AppNavigation(
                    onboardingRepository = onboardingRepository
                )
            }
        }
    }
}
