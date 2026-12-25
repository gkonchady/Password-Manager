package com.gk.apps.passwordmanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.session.SessionManager
import com.gk.apps.passwordmanager.session.SessionState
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
class DashboardViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _sideEffects = Channel<DashboardSideEffect>(Channel.BUFFERED)
    val sideEffects: Flow<DashboardSideEffect> = _sideEffects.receiveAsFlow()

    init {
        viewModelScope.launch {
            sessionManager.sessionState.collect { state ->
                val isUnlocked = state == SessionState.UNLOCKED
                _uiState.update { it.copy(isSessionUnlocked = isUnlocked) }
                if (!isUnlocked) {
                    _sideEffects.send(DashboardSideEffect.NavigateToLogin)
                }
            }
        }
    }

    fun onEvent(event: DashboardEvent) {
        when (event) {
            is DashboardEvent.SelectTab -> handleSelectTab(event.tab)
            is DashboardEvent.ConfirmTabSwitch -> handleConfirmTabSwitch()
            is DashboardEvent.DismissTabSwitchDialog -> handleDismissTabSwitchDialog()
            is DashboardEvent.SetTabDirty -> handleSetTabDirty(event.isDirty)
        }
    }

    private fun handleSelectTab(tab: DashboardTab) {
        val currentState = _uiState.value
        if (tab == currentState.selectedTab) return

        if (currentState.isCurrentTabDirty) {
            _uiState.update { it.copy(pendingTabSwitch = tab) }
        } else {
            _uiState.update { it.copy(selectedTab = tab) }
        }
    }

    private fun handleConfirmTabSwitch() {
        val pendingTab = _uiState.value.pendingTabSwitch ?: return
        _uiState.update {
            it.copy(
                selectedTab = pendingTab,
                isCurrentTabDirty = false,
                pendingTabSwitch = null
            )
        }
    }

    private fun handleDismissTabSwitchDialog() {
        _uiState.update { it.copy(pendingTabSwitch = null) }
    }

    private fun handleSetTabDirty(isDirty: Boolean) {
        _uiState.update { it.copy(isCurrentTabDirty = isDirty) }
    }
}
