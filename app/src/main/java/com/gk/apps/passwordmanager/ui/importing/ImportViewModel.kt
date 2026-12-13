package com.gk.apps.passwordmanager.ui.importing

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gk.apps.passwordmanager.data.credential.CredentialRepository
import com.gk.apps.passwordmanager.data.importing.CsvParser
import com.gk.apps.passwordmanager.di.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val credentialRepository: CredentialRepository,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    fun onEvent(event: ImportEvent) {
        when (event) {
            is ImportEvent.StartImport -> processCsvImport(event.uri)
            ImportEvent.DismissNotification -> dismissNotification()
        }
    }

    private fun processCsvImport(uri: Uri) {
        if (_uiState.value.isImporting) return

        _uiState.update {
            it.copy(
                isImporting = true,
                successCount = null,
                failureReason = null
            )
        }

        viewModelScope.launch {
            val parseResult = withContext(ioDispatcher) {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                        ?: return@withContext Result.failure(IllegalArgumentException("Unable to open selected file"))
                    CsvParser.parseCsv(inputStream)
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            parseResult.fold(
                onSuccess = { credentials ->
                    val insertResult = credentialRepository.insertBatch(credentials)
                    insertResult.fold(
                        onSuccess = { inserted ->
                            _uiState.update {
                                it.copy(
                                    isImporting = false,
                                    successCount = inserted.size,
                                    failureReason = null
                                )
                            }
                        },
                        onFailure = { error ->
                            Log.e(TAG, "CSV batch insertion failed: ${error.message}", error)
                            _uiState.update {
                                it.copy(
                                    isImporting = false,
                                    successCount = null,
                                    failureReason = "The file could not be processed. Check the format and try again."
                                )
                            }
                        }
                    )
                },
                onFailure = { error ->
                    Log.e(TAG, "CSV parsing failed: ${error.message}", error)
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            successCount = null,
                            failureReason = "The file could not be processed. Check the format and try again."
                        )
                    }
                }
            )
        }
    }

    private fun dismissNotification() {
        _uiState.update {
            it.copy(
                successCount = null,
                failureReason = null
            )
        }
    }

    companion object {
        private const val TAG = "ImportViewModel"
    }
}
