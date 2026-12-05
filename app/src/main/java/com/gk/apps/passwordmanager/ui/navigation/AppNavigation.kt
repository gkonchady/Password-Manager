package com.gk.apps.passwordmanager.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepository
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.welcome.WelcomeRoute

object Destinations {
    const val WELCOME = "welcome"
    const val BIOMETRIC_SETUP = "biometric_setup"
    const val VAULT_DASHBOARD = "vault_dashboard"
}

@Composable
fun AppNavigation(
    onboardingRepository: OnboardingRepository,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val isOnboardingCompleted by onboardingRepository.isOnboardingCompleted.collectAsStateWithLifecycle()

    val startDestination = if (isOnboardingCompleted) {
        Destinations.VAULT_DASHBOARD
    } else {
        Destinations.WELCOME
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Destinations.WELCOME) {
            WelcomeRoute(
                onNavigateToBiometricSetup = {
                    navController.navigate(Destinations.BIOMETRIC_SETUP)
                }
            )
        }
        composable(Destinations.BIOMETRIC_SETUP) {
            PlaceholderScreen(title = "Biometric Setup")
        }
        composable(Destinations.VAULT_DASHBOARD) {
            PlaceholderScreen(title = "Vault Dashboard")
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
    }
}
