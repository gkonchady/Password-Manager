package com.gk.apps.passwordmanager.ui.biometricsetup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareHelper
import com.gk.apps.passwordmanager.data.biometric.BiometricHardwareStatus
import com.gk.apps.passwordmanager.data.biometric.BiometricPreferenceRepository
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
class BiometricSetupViewModel @Inject constructor(
    private val biometricHardwareHelper: BiometricHardwareHelper,
    private val biometricPreferenceRepository: BiometricPreferenceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BiometricSetupUiState())
    val uiState: StateFlow<BiometricSetupUiState> = _uiState.asStateFlow()

    private val _sideEffect = Channel<BiometricSetupSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<BiometricSetupSideEffect> = _sideEffect.receiveAsFlow()

    init {
        checkHardwareStatus()
    }

    private fun checkHardwareStatus() {
        val status = biometricHardwareHelper.getBiometricStatus()
        val defaultEnabled = status == BiometricHardwareStatus.AVAILABLE
        biometricPreferenceRepository.setBiometricEnabled(defaultEnabled)

        _uiState.update { currentState ->
            currentState.copy(
                biometricStatus = status,
                isBiometricEnabled = defaultEnabled
            )
        }
    }

    fun onEvent(event: BiometricSetupEvent) {
        when (event) {
            is BiometricSetupEvent.OnToggleBiometric -> {
                biometricPreferenceRepository.setBiometricEnabled(event.enabled)
                _uiState.update { it.copy(isBiometricEnabled = event.enabled) }
            }
            BiometricSetupEvent.OnContinueClicked -> {
                viewModelScope.launch {
                    val enabled = _uiState.value.isBiometricEnabled &&
                            _uiState.value.biometricStatus == BiometricHardwareStatus.AVAILABLE
                    _sideEffect.send(BiometricSetupSideEffect.NavigateToMasterPasswordSetup(enabled))
                }
            }
            BiometricSetupEvent.OnBackClicked -> {
                viewModelScope.launch {
                    _sideEffect.send(BiometricSetupSideEffect.NavigateBack)
                }
            }
        }
    }
}
