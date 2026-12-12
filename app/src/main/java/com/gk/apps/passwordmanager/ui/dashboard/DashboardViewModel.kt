package com.gk.apps.passwordmanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.data.credential.Credential
import com.gk.apps.passwordmanager.data.credential.CredentialRepository
import com.gk.apps.passwordmanager.session.SessionManager
import com.gk.apps.passwordmanager.session.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val credentialRepository: CredentialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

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

        viewModelScope.launch {
            combine(credentialRepository.credentials, _searchQuery) { rawList, query ->
                val sortedList = rawList.sortedWith(
                    compareBy<Credential, String>(String.CASE_INSENSITIVE_ORDER) { it.name }
                        .thenBy { it.id }
                )
                val filteredList = if (query.isBlank()) {
                    sortedList
                } else {
                    sortedList.filter { it.name.contains(query.trim(), ignoreCase = true) }
                }
                val isEmptyVault = rawList.isEmpty()
                val isNoMatch = rawList.isNotEmpty() && filteredList.isEmpty()

                uiState.value.copy(
                    searchQuery = query,
                    credentials = filteredList,
                    isEmptyVault = isEmptyVault,
                    isNoMatch = isNoMatch
                )
            }.collect { updatedState ->
                _uiState.value = updatedState
            }
        }
    }

    fun onEvent(event: DashboardEvent) {
        when (event) {
            is DashboardEvent.SelectTab -> handleSelectTab(event.tab)
            is DashboardEvent.ConfirmTabSwitch -> handleConfirmTabSwitch()
            is DashboardEvent.DismissTabSwitchDialog -> handleDismissTabSwitchDialog()
            is DashboardEvent.SetTabDirty -> handleSetTabDirty(event.isDirty)
            is DashboardEvent.UpdateSearchQuery -> handleUpdateSearchQuery(event.query)
            is DashboardEvent.ClearSearchQuery -> handleClearSearchQuery()
            is DashboardEvent.ClickCredential -> handleClickCredential(event.credentialId)
            is DashboardEvent.ClickAddCredential -> handleSelectTab(DashboardTab.ADD_TO_VAULT)
            is DashboardEvent.ClickImportCredentials -> handleSelectTab(DashboardTab.IMPORT)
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

    private fun handleUpdateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun handleClearSearchQuery() {
        _searchQuery.value = ""
    }

    private fun handleClickCredential(credentialId: String) {
        viewModelScope.launch {
            _sideEffects.send(DashboardSideEffect.NavigateToCredentialDetails(credentialId))
        }
    }
}
