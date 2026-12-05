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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gk.apps.passwordmanager.crypto.CryptoManager
import com.gk.apps.passwordmanager.crypto.NativeCryptoManager
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.BiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.SyntheticBiometricPreferenceRepository
import com.gk.apps.passwordmanager.data.onboarding.OnboardingRepository
import com.gk.apps.passwordmanager.data.vault.SyntheticVaultRepository
import com.gk.apps.passwordmanager.data.vault.VaultRepository
import com.gk.apps.passwordmanager.ui.biometricsetup.BiometricSetupRoute
import com.gk.apps.passwordmanager.ui.biometricsetup.BiometricSetupViewModel
import com.gk.apps.passwordmanager.ui.masterpasswordsetup.MasterPasswordSetupRoute
import com.gk.apps.passwordmanager.ui.masterpasswordsetup.MasterPasswordSetupViewModel
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.welcome.WelcomeRoute

object Destinations {
    const val WELCOME = "welcome"
    const val BIOMETRIC_SETUP = "biometric_setup"
    const val MASTER_PASSWORD_SETUP = "master_password_setup"
    const val VAULT_DASHBOARD = "vault_dashboard"
}

@Composable
fun AppNavigation(
    onboardingRepository: OnboardingRepository,
    modifier: Modifier = Modifier,
    biometricHardwareHelper: BiometricHardwareHelper = SyntheticBiometricHardwareHelper(),
    biometricPreferenceRepository: BiometricPreferenceRepository = SyntheticBiometricPreferenceRepository(),
    cryptoManager: CryptoManager = NativeCryptoManager(),
    vaultRepository: VaultRepository = SyntheticVaultRepository(),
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
            val viewModel: BiometricSetupViewModel = viewModel {
                BiometricSetupViewModel(
                    biometricHardwareHelper = biometricHardwareHelper,
                    biometricPreferenceRepository = biometricPreferenceRepository
                )
            }
            BiometricSetupRoute(
                viewModel = viewModel,
                onNavigateToMasterPasswordSetup = { _ ->
                    navController.navigate(Destinations.MASTER_PASSWORD_SETUP)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Destinations.MASTER_PASSWORD_SETUP) {
            val viewModel: MasterPasswordSetupViewModel = viewModel {
                MasterPasswordSetupViewModel(
                    cryptoManager = cryptoManager,
                    biometricPreferenceRepository = biometricPreferenceRepository,
                    onboardingRepository = onboardingRepository,
                    vaultRepository = vaultRepository
                )
            }
            MasterPasswordSetupRoute(
                viewModel = viewModel,
                onNavigateToVaultDashboard = {
                    navController.navigate(Destinations.VAULT_DASHBOARD) {
                        popUpTo(Destinations.WELCOME) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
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
