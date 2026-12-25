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
            is DashboardEvent.UpdateAddName -> handleUpdateAddName(event.name)
            is DashboardEvent.UpdateAddUsername -> handleUpdateAddUsername(event.username)
            is DashboardEvent.UpdateAddPassword -> handleUpdateAddPassword(event.password)
            is DashboardEvent.ToggleAddPasswordVisibility -> handleToggleAddPasswordVisibility()
            is DashboardEvent.SaveCredential -> handleSaveCredential()
            is DashboardEvent.OpenPasswordGenerator -> handleOpenPasswordGenerator()
            is DashboardEvent.ClosePasswordGenerator -> handleClosePasswordGenerator()
            is DashboardEvent.OnGeneratedPasswordSelected -> handleOnGeneratedPasswordSelected(event.password)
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

    private fun handleUpdateAddName(name: String) {
        _uiState.update { state ->
            val newState = state.copy(addName = name)
            newState.copy(isCurrentTabDirty = isAddFormDirty(newState))
        }
    }

    private fun handleUpdateAddUsername(username: String) {
        _uiState.update { state ->
            val newState = state.copy(addUsername = username)
            newState.copy(isCurrentTabDirty = isAddFormDirty(newState))
        }
    }

    private fun handleUpdateAddPassword(password: String) {
        _uiState.update { state ->
            val newState = state.copy(addPassword = password)
            newState.copy(isCurrentTabDirty = isAddFormDirty(newState))
        }
    }

    private fun handleToggleAddPasswordVisibility() {
        _uiState.update { it.copy(isAddPasswordVisible = !it.isAddPasswordVisible) }
    }

    private fun handleOpenPasswordGenerator() {
        _uiState.update { it.copy(isGeneratorSheetOpen = true) }
    }

    private fun handleClosePasswordGenerator() {
        _uiState.update { it.copy(isGeneratorSheetOpen = false) }
    }

    private fun handleOnGeneratedPasswordSelected(password: String) {
        _uiState.update { state ->
            val newState = state.copy(
                addPassword = password,
                isGeneratorSheetOpen = false
            )
            newState.copy(isCurrentTabDirty = isAddFormDirty(newState))
        }
    }

    private fun handleSaveCredential() {
        val currentState = _uiState.value
        if (!currentState.isAddFormValid || currentState.isSavingCredential) return

        _uiState.update { it.copy(isSavingCredential = true) }

        viewModelScope.launch {
            val result = credentialRepository.create(
                name = currentState.addName,
                username = currentState.addUsername,
                password = currentState.addPassword
            )

            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            addName = "",
                            addUsername = "",
                            addPassword = "",
                            isSavingCredential = false,
                            isCurrentTabDirty = false,
                            selectedTab = DashboardTab.VAULT
                        )
                    }
                    _sideEffects.send(DashboardSideEffect.ShowSnackbar("Credential saved to Vault"))
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isSavingCredential = false) }
                    val errorMsg = error.message ?: "Failed to save credential"
                    _sideEffects.send(DashboardSideEffect.ShowSnackbar(errorMsg))
                }
            )
        }
    }

    private fun isAddFormDirty(state: DashboardUiState): Boolean {
        return state.addName.isNotEmpty() || state.addUsername.isNotEmpty() || state.addPassword.isNotEmpty()
    }
}
