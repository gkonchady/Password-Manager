package com.example.passwordmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.passwordmanager.navigation.Route
import com.example.passwordmanager.ui.screens.BiometricSetupScreen
import com.example.passwordmanager.ui.screens.MasterPasswordScreen
import com.example.passwordmanager.ui.screens.WelcomeScreen
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.viewmodel.SetupViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PasswordManagerTheme {
                PasswordManagerApp()
            }
        }
    }
}

@Composable
fun PasswordManagerApp() {
    val navController = rememberNavController()
    val setupViewModel: SetupViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Route.Welcome.javaClass.name,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        composable(Route.Welcome.javaClass.name) {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Route.BiometricSetup.javaClass.name)
                }
            )
        }
        composable(Route.BiometricSetup.javaClass.name) {
            BiometricSetupScreen(
                viewModel = setupViewModel,
                onBack = { navController.popBackStack() },
                onContinue = {
                    navController.navigate(Route.MasterPassword.javaClass.name)
                }
            )
        }
        composable(Route.MasterPassword.javaClass.name) {
            MasterPasswordScreen(
                viewModel = setupViewModel,
                onBack = { navController.popBackStack() },
                onFinish = {
                    // Navigate to Main Vault (Not in scope)
                }
            )
        }
    }
}
