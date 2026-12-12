package com.gk.apps.passwordmanager.ui.generator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gk.apps.passwordmanager.R
import com.gk.apps.passwordmanager.ui.theme.AccentPurple
import com.gk.apps.passwordmanager.ui.theme.DarkBackground
import com.gk.apps.passwordmanager.ui.theme.IconContainerDark
import com.gk.apps.passwordmanager.ui.theme.PasswordManagerTheme
import com.gk.apps.passwordmanager.ui.theme.PrimaryPurple
import com.gk.apps.passwordmanager.ui.theme.SurfaceDark
import com.gk.apps.passwordmanager.ui.theme.TextPrimary
import com.gk.apps.passwordmanager.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordGeneratorBottomSheet(
    onDismissRequest: () -> Unit,
    onPasswordSelected: (String) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PasswordGeneratorViewModel = hiltViewModel(),
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.generator_copy_desc)

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is PasswordGeneratorSideEffect.PasswordSelected -> {
                    onPasswordSelected(effect.password)
                }
                is PasswordGeneratorSideEffect.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                    onShowSnackbar(copiedMessage)
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary,
        modifier = modifier
    ) {
        PasswordGeneratorContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            onCloseClick = onDismissRequest
        )
    }
}

@Composable
fun PasswordGeneratorContent(
    uiState: PasswordGeneratorUiState,
    onEvent: (PasswordGeneratorEvent) -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.config
    val canDisableMore = config.enabledCategoriesCount > 1

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCloseClick) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.generator_close_desc),
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.generator_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkBackground)
                .border(1.dp, PrimaryPurple.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = uiState.generatedPassword,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onEvent(PasswordGeneratorEvent.CopyPassword) }) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.generator_copy_desc),
                        tint = AccentPurple
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.generator_length_label, config.length),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            value = config.length.toFloat(),
            onValueChange = { onEvent(PasswordGeneratorEvent.UpdateLength(it.toInt())) },
            valueRange = 8f..64f,
            colors = SliderDefaults.colors(
                thumbColor = AccentPurple,
                activeTrackColor = PrimaryPurple,
                inactiveTrackColor = IconContainerDark
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        CategorySwitchRow(
            label = stringResource(R.string.generator_uppercase_label),
            checked = config.includeUppercase,
            enabled = !config.includeUppercase || canDisableMore,
            onCheckedChange = { onEvent(PasswordGeneratorEvent.ToggleUppercase) }
        )

        CategorySwitchRow(
            label = stringResource(R.string.generator_lowercase_label),
            checked = config.includeLowercase,
            enabled = !config.includeLowercase || canDisableMore,
            onCheckedChange = { onEvent(PasswordGeneratorEvent.ToggleLowercase) }
        )

        CategorySwitchRow(
            label = stringResource(R.string.generator_numbers_label),
            checked = config.includeNumbers,
            enabled = !config.includeNumbers || canDisableMore,
            onCheckedChange = { onEvent(PasswordGeneratorEvent.ToggleNumbers) }
        )

        CategorySwitchRow(
            label = stringResource(R.string.generator_symbols_label),
            checked = config.includeSymbols,
            enabled = !config.includeSymbols || canDisableMore,
            onCheckedChange = { onEvent(PasswordGeneratorEvent.ToggleSymbols) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onEvent(PasswordGeneratorEvent.UsePassword) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = stringResource(R.string.generator_use_password_button),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkBackground
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CategorySwitchRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) TextPrimary else TextSecondary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = PrimaryPurple,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = IconContainerDark
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PasswordGeneratorContentPreview() {
    PasswordManagerTheme {
        PasswordGeneratorContent(
            uiState = PasswordGeneratorUiState(generatedPassword = "F7g!mKz9wQpL2vX"),
            onEvent = {},
            onCloseClick = {}
        )
    }
}
