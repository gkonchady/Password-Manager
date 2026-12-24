package com.gk.apps.passwordmanager.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.gk.apps.passwordmanager.ui.dashboard.DashboardRoute
import com.gk.apps.passwordmanager.ui.masterpasswordlogin.MasterPasswordLoginRoute
import com.gk.apps.passwordmanager.ui.masterpasswordsetup.MasterPasswordSetupRoute
import com.gk.apps.passwordmanager.ui.welcome.WelcomeRoute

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
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            )
        }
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
        composable<Route.VaultDashboard> { backStackEntry ->
            val isBiometricAvailable = remember {
                biometricPreferenceRepository.isBiometricEnabled.value &&
                        biometricHardwareHelper.getBiometricStatus() == BiometricHardwareStatus.AVAILABLE
            }
            DashboardRoute(
                savedStateHandle = backStackEntry.savedStateHandle,
                onNavigateToLogin = {
                    val targetRoute: Any = if (isBiometricAvailable) Route.BiometricLogin else Route.MasterPasswordLogin
                    navController.navigate(targetRoute) {
                        popUpTo<Route.VaultDashboard> { inclusive = true }
                    }
                },
                onNavigateToCredentialDetails = { id ->
                    navController.navigate(Route.CredentialDetails(id))
                }
            )
        }
        composable<Route.CredentialDetails> {
            com.gk.apps.passwordmanager.ui.details.CredentialDetailsRoute(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateBackWithSnackbar = { message ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("dashboard_snackbar_message", message)
                    navController.popBackStack()
                }
            )
        }
    }
}
