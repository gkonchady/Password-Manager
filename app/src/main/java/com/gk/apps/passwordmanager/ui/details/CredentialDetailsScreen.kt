package com.gk.apps.passwordmanager.ui.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gk.apps.passwordmanager.R
import com.gk.apps.passwordmanager.data.credential.Credential
import com.gk.apps.passwordmanager.ui.dashboard.DashboardTab
import com.gk.apps.passwordmanager.ui.theme.AccentPurple
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.IconContainerDark
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme
import com.gk.apps.passwordmanager.ui.theme.PrimaryPurple
import com.gk.apps.passwordmanager.ui.theme.SurfaceDark
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.theme.TextSecondary

@Composable
fun CredentialDetailsRoute(
    onNavigateBack: () -> Unit,
    onNavigateBackWithSnackbar: (String) -> Unit = { onNavigateBack() },
    modifier: Modifier = Modifier,
    viewModel: CredentialDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                CredentialDetailsSideEffect.NavigateBack -> onNavigateBack()
                is CredentialDetailsSideEffect.NavigateBackWithSnackbar -> {
                    onNavigateBackWithSnackbar(effect.message)
                }
                is CredentialDetailsSideEffect.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                }
                is CredentialDetailsSideEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    CredentialDetailsScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun CredentialDetailsScreen(
    uiState: CredentialDetailsUiState,
    onEvent: (CredentialDetailsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    BackHandler(enabled = uiState.isDirty) {
        onEvent(CredentialDetailsEvent.OnBackClicked)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            DetailsBottomBar()
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = AccentPurple,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                CredentialDetailsFormContent(
                    uiState = uiState,
                    onEvent = onEvent,
                    onNavigateBack = onNavigateBack
                )
            }

            if (uiState.hasUnsavedChangesDialog) {
                DiscardChangesDialog(
                    onConfirm = { onEvent(CredentialDetailsEvent.ConfirmDiscardChanges) },
                    onDismiss = { onEvent(CredentialDetailsEvent.DismissDiscardDialog) }
                )
            }

            if (uiState.hasDeleteConfirmationDialog) {
                DeleteConfirmationDialog(
                    onConfirm = { onEvent(CredentialDetailsEvent.ConfirmDeleteCredential) },
                    onDismiss = { onEvent(CredentialDetailsEvent.DismissDeleteDialog) }
                )
            }
        }
    }
}

@Composable
private fun CredentialDetailsFormContent(
    uiState: CredentialDetailsUiState,
    onEvent: (CredentialDetailsEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val titleText = if (uiState.isEditMode) {
        uiState.editName.ifEmpty { stringResource(R.string.app_name) }
    } else {
        uiState.initialCredential?.name ?: stringResource(R.string.app_name)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (uiState.isDirty) {
                    onEvent(CredentialDetailsEvent.OnBackClicked)
                } else {
                    onNavigateBack()
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Name Field
        Text(
            text = stringResource(R.string.add_credential_name_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.editName,
            onValueChange = { onEvent(CredentialDetailsEvent.UpdateName(it)) },
            readOnly = !uiState.isEditMode,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { onEvent(CredentialDetailsEvent.CopyName) }) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.details_copy_field, "Name"),
                        tint = TextSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = IconContainerDark
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Username Field
        Text(
            text = stringResource(R.string.add_credential_username_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.editUsername,
            onValueChange = { onEvent(CredentialDetailsEvent.UpdateUsername(it)) },
            readOnly = !uiState.isEditMode,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { onEvent(CredentialDetailsEvent.CopyUsername) }) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.details_copy_field, "Username"),
                        tint = TextSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = IconContainerDark
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password Field
        Text(
            text = stringResource(R.string.add_credential_password_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.editPassword,
            onValueChange = { onEvent(CredentialDetailsEvent.UpdatePassword(it)) },
            readOnly = !uiState.isEditMode,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onEvent(CredentialDetailsEvent.TogglePasswordVisibility) }) {
                        Icon(
                            imageVector = if (uiState.isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                    IconButton(onClick = { onEvent(CredentialDetailsEvent.CopyPassword) }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.details_copy_field, "Password"),
                            tint = TextSecondary
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    if (uiState.isEditMode && uiState.isDirty && uiState.isValid && !uiState.isSaving) {
                        onEvent(CredentialDetailsEvent.SaveCredential)
                    }
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = IconContainerDark
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Primary Action Button (Edit in Details Mode, Save in Edit Mode)
        val buttonText = if (uiState.isEditMode) {
            stringResource(R.string.details_save_button)
        } else {
            stringResource(R.string.details_edit_button)
        }

        val isButtonEnabled = if (uiState.isEditMode) {
            uiState.isDirty && uiState.isValid && !uiState.isSaving
        } else {
            !uiState.isDeleting
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                if (uiState.isEditMode) {
                    onEvent(CredentialDetailsEvent.SaveCredential)
                } else {
                    onEvent(CredentialDetailsEvent.ToggleEditMode)
                }
            },
            enabled = isButtonEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentPurple,
                disabledContainerColor = AccentPurple.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = buttonText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkBackground
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Delete Button below Edit/Save
        OutlinedButton(
            onClick = {
                focusManager.clearFocus()
                onEvent(CredentialDetailsEvent.ClickDeleteCredential)
            },
            enabled = !uiState.isSaving && !uiState.isDeleting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            border = BorderStroke(1.dp, Color(0xFFEF5350)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = stringResource(R.string.details_delete_button),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF5350)
            )
        }
    }
}

@Composable
private fun DetailsBottomBar(
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = SurfaceDark,
        tonalElevation = 0.dp
    ) {
        DashboardTab.entries.forEach { tab ->
            val isSelected = tab == DashboardTab.VAULT
            NavigationBarItem(
                selected = isSelected,
                onClick = {},
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = stringResource(id = tab.titleRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(id = tab.titleRes),
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TextPrimary,
                    selectedTextColor = AccentPurple,
                    indicatorColor = PrimaryPurple.copy(alpha = 0.4f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Composable
private fun DiscardChangesDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.details_discard_title),
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.details_discard_msg),
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text(
                    text = stringResource(R.string.details_discard_confirm),
                    color = TextPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.details_discard_cancel),
                    color = AccentPurple
                )
            }
        },
        containerColor = SurfaceDark,
        modifier = modifier
    )
}

@Composable
private fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.details_delete_dialog_title),
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.details_delete_dialog_msg),
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
            ) {
                Text(
                    text = stringResource(R.string.details_delete_dialog_confirm),
                    color = TextPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.details_delete_dialog_cancel),
                    color = AccentPurple
                )
            }
        },
        containerColor = SurfaceDark,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun CredentialDetailsScreenPreview() {
    PasswordManagerTheme {
        CredentialDetailsScreen(
            uiState = CredentialDetailsUiState(
                initialCredential = Credential(
                    id = "1",
                    name = "Google",
                    username = "jane.doe@example.com",
                    password = "secretPassword"
                ),
                editName = "Google",
                editUsername = "jane.doe@example.com",
                editPassword = "secretPassword",
                isLoading = false
            ),
            onEvent = {}
        )
    }
}
