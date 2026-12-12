package com.gk.apps.passwordmanager.ui.generator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.crypto.PasswordGenerator
import com.gk.apps.passwordmanager.crypto.PasswordGeneratorConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PasswordGeneratorViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordGeneratorUiState())
    val uiState: StateFlow<PasswordGeneratorUiState> = _uiState.asStateFlow()

    private val _sideEffects = Channel<PasswordGeneratorSideEffect>(Channel.BUFFERED)
    val sideEffects: Flow<PasswordGeneratorSideEffect> = _sideEffects.receiveAsFlow()

    init {
        generateNewPassword(_uiState.value.config)
    }

    fun onEvent(event: PasswordGeneratorEvent) {
        when (event) {
            is PasswordGeneratorEvent.UpdateLength -> handleUpdateLength(event.length)
            is PasswordGeneratorEvent.ToggleUppercase -> handleToggleUppercase()
            is PasswordGeneratorEvent.ToggleLowercase -> handleToggleLowercase()
            is PasswordGeneratorEvent.ToggleNumbers -> handleToggleNumbers()
            is PasswordGeneratorEvent.ToggleSymbols -> handleToggleSymbols()
            is PasswordGeneratorEvent.RegeneratePassword -> generateNewPassword(_uiState.value.config)
            is PasswordGeneratorEvent.UsePassword -> handleUsePassword()
            is PasswordGeneratorEvent.CopyPassword -> handleCopyPassword()
        }
    }

    private fun handleUpdateLength(length: Int) {
        val newConfig = _uiState.value.config.copy(length = length.coerceIn(8, 64))
        generateNewPassword(newConfig)
    }

    private fun handleToggleUppercase() {
        val current = _uiState.value.config
        if (current.includeUppercase && current.enabledCategoriesCount <= 1) return
        val newConfig = current.copy(includeUppercase = !current.includeUppercase)
        generateNewPassword(newConfig)
    }

    private fun handleToggleLowercase() {
        val current = _uiState.value.config
        if (current.includeLowercase && current.enabledCategoriesCount <= 1) return
        val newConfig = current.copy(includeLowercase = !current.includeLowercase)
        generateNewPassword(newConfig)
    }

    private fun handleToggleNumbers() {
        val current = _uiState.value.config
        if (current.includeNumbers && current.enabledCategoriesCount <= 1) return
        val newConfig = current.copy(includeNumbers = !current.includeNumbers)
        generateNewPassword(newConfig)
    }

    private fun handleToggleSymbols() {
        val current = _uiState.value.config
        if (current.includeSymbols && current.enabledCategoriesCount <= 1) return
        val newConfig = current.copy(includeSymbols = !current.includeSymbols)
        generateNewPassword(newConfig)
    }

    private fun generateNewPassword(config: PasswordGeneratorConfig) {
        val newPassword = PasswordGenerator.generate(config)
        _uiState.update {
            it.copy(
                config = config,
                generatedPassword = newPassword
            )
        }
    }

    private fun handleUsePassword() {
        val currentPassword = _uiState.value.generatedPassword
        viewModelScope.launch {
            _sideEffects.send(PasswordGeneratorSideEffect.PasswordSelected(currentPassword))
        }
    }

    private fun handleCopyPassword() {
        val currentPassword = _uiState.value.generatedPassword
        viewModelScope.launch {
            _sideEffects.send(PasswordGeneratorSideEffect.CopyToClipboard(currentPassword))
        }
    }
}
