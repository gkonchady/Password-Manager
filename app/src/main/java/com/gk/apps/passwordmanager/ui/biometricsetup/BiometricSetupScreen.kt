package com.gk.apps.passwordmanager.ui.biometricsetup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.gk.apps.passwordmanager.R
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareStatus
import com.gk.apps.passwordmanager.ui.theme.AccentPurple
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.IconContainerDark
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme
import com.gk.apps.passwordmanager.ui.theme.PrimaryPurple
import com.gk.apps.passwordmanager.ui.theme.SurfaceDark
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.theme.TextSecondary

@Composable
fun BiometricSetupRoute(
    onNavigateToMasterPasswordSetup: (isBiometricEnabled: Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BiometricSetupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.sideEffect.collect { sideEffect ->
            when (sideEffect) {
                is BiometricSetupSideEffect.NavigateToMasterPasswordSetup -> {
                    onNavigateToMasterPasswordSetup(sideEffect.isBiometricEnabled)
                }
                BiometricSetupSideEffect.NavigateBack -> {
                    onNavigateBack()
                }
            }
        }
    }

    BiometricSetupScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
fun BiometricSetupScreen(
    uiState: BiometricSetupUiState,
    onEvent: (BiometricSetupEvent) -> Unit,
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Row with Back Button and Title
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { onEvent(BiometricSetupEvent.OnBackClicked) },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.biometric_setup_back_button_desc),
                            tint = TextPrimary
                        )
                    }

                    Text(
                        text = stringResource(R.string.biometric_setup_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Step Indicator (1 Biometric -- 2 Master Password)
                SecurityStepIndicator(
                    currentStep = 1,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Centered Fingerprint Icon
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
                            contentDescription = stringResource(R.string.biometric_setup_fingerprint_icon_desc),
                            tint = AccentPurple,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Header Title
                Text(
                    text = stringResource(R.string.biometric_setup_header_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle / Description
                Text(
                    text = stringResource(R.string.biometric_setup_header_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Toggle Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceDark
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.biometric_setup_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.biometric_setup_card_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Switch(
                            checked = uiState.isBiometricEnabled &&
                                    uiState.biometricStatus == BiometricHardwareStatus.AVAILABLE,
                            onCheckedChange = { enabled ->
                                onEvent(BiometricSetupEvent.OnToggleBiometric(enabled))
                            },
                            enabled = uiState.biometricStatus == BiometricHardwareStatus.AVAILABLE,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryPurple,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = IconContainerDark
                            )
                        )
                    }
                }

                // Hardware Status Banner if not AVAILABLE
                if (uiState.biometricStatus != BiometricHardwareStatus.AVAILABLE) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = IconContainerDark
                    ) {
                        Text(
                            text = when (uiState.biometricStatus) {
                                BiometricHardwareStatus.NOT_ENROLLED -> stringResource(R.string.biometric_setup_status_not_enrolled)
                                BiometricHardwareStatus.UNSUPPORTED -> stringResource(R.string.biometric_setup_status_unsupported)
                                BiometricHardwareStatus.AVAILABLE -> ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentPurple,
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Start
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Bottom Action Area (Continue Button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { onEvent(BiometricSetupEvent.OnContinueClicked) },
                    modifier = Modifier
                        .height(52.dp)
                        .width(140.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = TextPrimary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.biometric_setup_button_continue),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SecurityStepIndicator(
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Step 1
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = if (currentStep >= 1) PrimaryPurple else IconContainerDark
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "1",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.biometric_setup_step_1),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (currentStep == 1) FontWeight.Bold else FontWeight.Normal,
                color = if (currentStep == 1) TextPrimary else TextSecondary
            )
        }

        // Connecting Line
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(2.dp)
                .padding(horizontal = 8.dp)
                .background(
                    color = if (currentStep > 1) PrimaryPurple else IconContainerDark,
                    shape = RoundedCornerShape(1.dp)
                )
        )

        // Step 2
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = if (currentStep >= 2) PrimaryPurple else IconContainerDark
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "2",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (currentStep >= 2) TextPrimary else TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.biometric_setup_step_2),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (currentStep == 2) FontWeight.Bold else FontWeight.Normal,
                color = if (currentStep == 2) TextPrimary else TextSecondary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BiometricSetupScreenPreview() {
    PasswordManagerTheme {
        BiometricSetupScreen(
            uiState = BiometricSetupUiState(
                biometricStatus = BiometricHardwareStatus.AVAILABLE,
                isBiometricEnabled = true
            ),
            onEvent = {}
        )
    }
}
