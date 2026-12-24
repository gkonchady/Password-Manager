package com.gk.apps.passwordmanager.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.data.credential.CredentialRepository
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
class CredentialDetailsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val credentialRepository: CredentialRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CredentialDetailsUiState())
    val uiState: StateFlow<CredentialDetailsUiState> = _uiState.asStateFlow()

    private val _sideEffects = Channel<CredentialDetailsSideEffect>(Channel.BUFFERED)
    val sideEffects: Flow<CredentialDetailsSideEffect> = _sideEffects.receiveAsFlow()

    init {
        viewModelScope.launch {
            sessionManager.sessionState.collect { state ->
                if (state == SessionState.LOCKED) {
                    _uiState.update { it.copy(isPasswordVisible = false) }
                    _sideEffects.send(CredentialDetailsSideEffect.NavigateBack)
                }
            }
        }

        val initialId: String? = savedStateHandle["credentialId"]
        if (!initialId.isNullOrEmpty()) {
            loadCredential(initialId)
        }
    }

    fun onEvent(event: CredentialDetailsEvent) {
        when (event) {
            is CredentialDetailsEvent.LoadCredential -> loadCredential(event.credentialId)
            is CredentialDetailsEvent.UpdateName -> _uiState.update { it.copy(editName = event.name) }
            is CredentialDetailsEvent.UpdateUsername -> _uiState.update { it.copy(editUsername = event.username) }
            is CredentialDetailsEvent.UpdatePassword -> _uiState.update { it.copy(editPassword = event.password) }
            is CredentialDetailsEvent.TogglePasswordVisibility -> handleTogglePasswordVisibility()
            is CredentialDetailsEvent.ToggleEditMode -> handleToggleEditMode()
            is CredentialDetailsEvent.CopyName -> handleCopyField(_uiState.value.editName, "Name")
            is CredentialDetailsEvent.CopyUsername -> handleCopyField(_uiState.value.editUsername, "Username")
            is CredentialDetailsEvent.CopyPassword -> handleCopyField(_uiState.value.editPassword, "Password")
            is CredentialDetailsEvent.SaveCredential -> handleSaveCredential()
            is CredentialDetailsEvent.ClickDeleteCredential -> _uiState.update { it.copy(hasDeleteConfirmationDialog = true) }
            is CredentialDetailsEvent.ConfirmDeleteCredential -> handleConfirmDeleteCredential()
            is CredentialDetailsEvent.DismissDeleteDialog -> _uiState.update { it.copy(hasDeleteConfirmationDialog = false) }
            is CredentialDetailsEvent.OnBackClicked -> handleOnBackClicked()
            is CredentialDetailsEvent.ConfirmDiscardChanges -> handleConfirmDiscardChanges()
            is CredentialDetailsEvent.DismissDiscardDialog -> _uiState.update { it.copy(hasUnsavedChangesDialog = false) }
        }
    }

    private fun loadCredential(credentialId: String) {
        _uiState.update { it.copy(credentialId = credentialId, isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = credentialRepository.getById(credentialId)
            result.fold(
                onSuccess = { credential ->
                    if (credential != null) {
                        _uiState.update {
                            it.copy(
                                initialCredential = credential,
                                editName = credential.name,
                                editUsername = credential.username,
                                editPassword = credential.password,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Credential not found") }
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.localizedMessage ?: "Failed to load credential") }
                }
            )
        }
    }

    private fun handleTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    private fun handleToggleEditMode() {
        _uiState.update { currentState ->
            val nextEditMode = !currentState.isEditMode
            if (!nextEditMode && currentState.initialCredential != null) {
                // Reset fields when exiting edit mode
                currentState.copy(
                    isEditMode = false,
                    editName = currentState.initialCredential.name,
                    editUsername = currentState.initialCredential.username,
                    editPassword = currentState.initialCredential.password
                )
            } else {
                currentState.copy(isEditMode = nextEditMode)
            }
        }
    }

    private fun handleCopyField(text: String, label: String) {
        if (text.isEmpty()) return
        viewModelScope.launch {
            _sideEffects.send(CredentialDetailsSideEffect.CopyToClipboard(text = text, label = label))
            _sideEffects.send(CredentialDetailsSideEffect.ShowSnackbar("$label copied to clipboard"))
        }
    }

    private fun handleSaveCredential() {
        val currentState = _uiState.value
        val initial = currentState.initialCredential ?: return
        if (!currentState.isValid || currentState.isSaving) return

        _uiState.update { it.copy(isSaving = true) }

        val updatedCredential = initial.copy(
            name = currentState.editName,
            username = currentState.editUsername,
            password = currentState.editPassword
        )

        viewModelScope.launch {
            val result = credentialRepository.update(updatedCredential)
            result.fold(
                onSuccess = { saved ->
                    _uiState.update {
                        it.copy(
                            initialCredential = saved,
                            editName = saved.name,
                            editUsername = saved.username,
                            editPassword = saved.password,
                            isEditMode = false,
                            isSaving = false
                        )
                    }
                    _sideEffects.send(CredentialDetailsSideEffect.ShowSnackbar("Credential updated"))
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isSaving = false) }
                    val msg = error.localizedMessage ?: "Failed to update credential"
                    _sideEffects.send(CredentialDetailsSideEffect.ShowSnackbar(msg))
                }
            )
        }
    }

    private fun handleConfirmDeleteCredential() {
        val id = _uiState.value.credentialId
        if (id.isEmpty() || _uiState.value.isDeleting) return

        _uiState.update { it.copy(hasDeleteConfirmationDialog = false, isDeleting = true) }

        viewModelScope.launch {
            val result = credentialRepository.delete(id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isDeleting = false) }
                    _sideEffects.send(CredentialDetailsSideEffect.NavigateBackWithSnackbar("Credential deleted"))
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isDeleting = false) }
                    val msg = error.localizedMessage ?: "Failed to delete credential. Please try again."
                    _sideEffects.send(CredentialDetailsSideEffect.ShowSnackbar(msg))
                }
            )
        }
    }

    private fun handleOnBackClicked() {
        if (_uiState.value.isDirty) {
            _uiState.update { it.copy(hasUnsavedChangesDialog = true) }
        } else {
            viewModelScope.launch {
                _sideEffects.send(CredentialDetailsSideEffect.NavigateBack)
            }
        }
    }

    private fun handleConfirmDiscardChanges() {
        _uiState.update { currentState ->
            val initial = currentState.initialCredential
            currentState.copy(
                hasUnsavedChangesDialog = false,
                isEditMode = false,
                editName = initial?.name ?: currentState.editName,
                editUsername = initial?.username ?: currentState.editUsername,
                editPassword = initial?.password ?: currentState.editPassword
            )
        }
        viewModelScope.launch {
            _sideEffects.send(CredentialDetailsSideEffect.NavigateBack)
        }
    }
}
