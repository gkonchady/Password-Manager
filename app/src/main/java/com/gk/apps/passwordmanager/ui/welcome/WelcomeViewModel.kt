package com.gk.apps.passwordmanager.ui.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    private val _sideEffect = Channel<WelcomeSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<WelcomeSideEffect> = _sideEffect.receiveAsFlow()

    fun onEvent(event: WelcomeEvent) {
        when (event) {
            is WelcomeEvent.OnGetStartedClicked -> {
                viewModelScope.launch {
                    _sideEffect.send(WelcomeSideEffect.NavigateToBiometricSetup)
                }
            }
        }
    }
}
