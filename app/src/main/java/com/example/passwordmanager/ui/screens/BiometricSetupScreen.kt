package com.example.passwordmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.passwordmanager.ui.theme.*
import com.example.passwordmanager.viewmodel.SetupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricSetupScreen(
    viewModel: SetupViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Set up your security", color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Progress Indicator placeholder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(32.dp).background(LavenderAccent, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Text("1", color = DarkNavy)
                    }
                    Text("Biometric", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
                HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 16.dp).padding(bottom = 20.dp), color = LavenderAccent)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(32.dp).background(SurfaceDark, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Text("2", color = TextSecondary)
                    }
                    Text("Master Password", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(IconBackground, RoundedCornerShape(40.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Fingerprint,
                    contentDescription = null,
                    tint = LavenderAccent,
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Set up biometric login",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Use your device's fingerprint or face\nrecognition for quick, secure access.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Enable biometric login", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("Use fingerprint or face unlock", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Switch(
                    checked = uiState.biometricEnabled,
                    onCheckedChange = { viewModel.toggleBiometric(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DarkNavy,
                        checkedTrackColor = LavenderAccent,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = SurfaceDark,
                        uncheckedBorderColor = TextSecondary
                    )
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .align(Alignment.End)
                    .height(56.dp)
                    .widthIn(min = 140.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent)
            ) {
                Text(
                    text = "Continue",
                    color = DarkNavy,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
