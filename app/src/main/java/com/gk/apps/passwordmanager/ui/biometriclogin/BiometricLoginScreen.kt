package com.gk.apps.passwordmanager.ui.biometriclogin

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.gk.apps.passwordmanager.R
import com.gk.apps.passwordmanager.ui.theme.AccentPurple
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.IconContainerDark
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.theme.TextSecondary

@Composable
fun BiometricLoginRoute(
    onNavigateToVaultDashboard: () -> Unit,
    onNavigateToMasterPasswordLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BiometricLoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    LaunchedEffect(viewModel) {
        viewModel.sideEffect.collect { sideEffect ->
            when (sideEffect) {
                BiometricLoginSideEffect.TriggerBiometricPrompt -> {
                    if (activity != null) {
                        val executor = ContextCompat.getMainExecutor(activity)
                        val promptInfo = BiometricPrompt.PromptInfo.Builder()
                            .setTitle(activity.getString(R.string.biometric_login_prompt_title))
                            .setSubtitle(activity.getString(R.string.biometric_login_prompt_subtitle))
                            .setNegativeButtonText(activity.getString(R.string.biometric_login_use_master_password_instead))
                            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                            .build()

                        val biometricPrompt = BiometricPrompt(
                            activity,
                            executor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    super.onAuthenticationSucceeded(result)
                                    viewModel.onEvent(BiometricLoginEvent.OnBiometricSuccess)
                                }

                                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                    super.onAuthenticationError(errorCode, errString)
                                    viewModel.onEvent(BiometricLoginEvent.OnBiometricFailed)
                                }

                                override fun onAuthenticationFailed() {
                                    super.onAuthenticationFailed()
                                    viewModel.onEvent(BiometricLoginEvent.OnBiometricFailed)
                                }
                            }
                        )
                        biometricPrompt.authenticate(promptInfo)
                    } else {
                        viewModel.onEvent(BiometricLoginEvent.OnBiometricFailed)
                    }
                }
                BiometricLoginSideEffect.NavigateToVaultDashboard -> {
                    onNavigateToVaultDashboard()
                }
                BiometricLoginSideEffect.NavigateToMasterPasswordLogin -> {
                    onNavigateToMasterPasswordLogin()
                }
            }
        }
    }

    BiometricLoginScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
fun BiometricLoginScreen(
    uiState: BiometricLoginUiState,
    onEvent: (BiometricLoginEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // App Logo
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = IconContainerDark
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = stringResource(R.string.welcome_logo_content_description),
                            tint = AccentPurple,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // App Name
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(56.dp))

                // Central Fingerprint Icon Container
                Surface(
                    modifier = Modifier.size(96.dp),
                    shape = CircleShape,
                    color = IconContainerDark
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = stringResource(R.string.welcome_feature_biometric_icon_desc),
                            tint = AccentPurple,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Header Title
                Text(
                    text = stringResource(R.string.biometric_login_header_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle
                Text(
                    text = stringResource(R.string.biometric_login_header_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Bottom Link Button
            TextButton(
                onClick = { onEvent(BiometricLoginEvent.OnUseMasterPasswordClicked) },
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.biometric_login_use_master_password_instead),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AccentPurple,
                    textDecoration = TextDecoration.Underline,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BiometricLoginScreenPreview() {
    PasswordManagerTheme {
        BiometricLoginScreen(
            uiState = BiometricLoginUiState(),
            onEvent = {}
        )
    }
}
