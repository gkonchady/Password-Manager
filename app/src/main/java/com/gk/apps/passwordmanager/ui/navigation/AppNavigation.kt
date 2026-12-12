package com.gk.apps.passwordmanager.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareStatus
import com.gk.apps.passwordmanager.data.biometric.BiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepository
import com.gk.apps.passwordmanager.ui.biometriclogin.BiometricLoginRoute
import com.gk.apps.passwordmanager.ui.biometricsetup.BiometricSetupRoute
import com.gk.apps.passwordmanager.ui.masterpasswordlogin.MasterPasswordLoginRoute
import com.gk.apps.passwordmanager.ui.masterpasswordsetup.MasterPasswordSetupRoute
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.welcome.WelcomeRoute
import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    object Welcome : Route

    @Serializable
    object BiometricSetup : Route

    @Serializable
    object MasterPasswordSetup : Route

    @Serializable
    object BiometricLogin : Route

    @Serializable
    object MasterPasswordLogin : Route

    @Serializable
    object VaultDashboard : Route
}

@Composable
fun AppNavigation(
    onboardingRepository: OnboardingRepository,
    biometricHardwareHelper: BiometricHardwareHelper,
    biometricPreferenceRepository: BiometricPreferenceRepository,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val initialOnboardingCompleted = remember { onboardingRepository.isOnboardingCompleted.value }
    val initialBiometricEnabled = remember { biometricPreferenceRepository.isBiometricEnabled.value }

    val startDestination: Any = remember {
        if (initialOnboardingCompleted) {
            if (initialBiometricEnabled && biometricHardwareHelper.getBiometricStatus() == BiometricHardwareStatus.AVAILABLE) {
                Route.BiometricLogin
            } else {
                Route.MasterPasswordLogin
            }
        } else {
            Route.Welcome
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<Route.Welcome> {
            WelcomeRoute(
                onNavigateToBiometricSetup = {
                    navController.navigate(Route.BiometricSetup)
                }
            )
        }
        composable<Route.BiometricSetup> {
            BiometricSetupRoute(
                onNavigateToMasterPasswordSetup = { _ ->
                    navController.navigate(Route.MasterPasswordSetup)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<Route.MasterPasswordSetup> {
            MasterPasswordSetupRoute(
                onNavigateToVaultDashboard = {
                    navController.navigate(Route.VaultDashboard) {
                        popUpTo<Route.Welcome> { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<Route.BiometricLogin> {
            BiometricLoginRoute(
                onNavigateToVaultDashboard = {
                    navController.navigate(Route.VaultDashboard) {
                        popUpTo<Route.BiometricLogin> { inclusive = true }
                    }
                },
                onNavigateToMasterPasswordLogin = {
                    navController.navigate(Route.MasterPasswordLogin) {
                        popUpTo<Route.BiometricLogin> { inclusive = true }
                    }
                }
            )
        }
        composable<Route.MasterPasswordLogin> {
            MasterPasswordLoginRoute(
                onNavigateToVaultDashboard = {
                    navController.navigate(Route.VaultDashboard) {
                        popUpTo<Route.MasterPasswordLogin> { inclusive = true }
                    }
                }
            )
        }
        composable<Route.VaultDashboard> {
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
