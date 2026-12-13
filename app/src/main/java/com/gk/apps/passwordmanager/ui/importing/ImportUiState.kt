package com.gk.apps.passwordmanager.ui.importing

data class ImportUiState(
    val isImporting: Boolean = false,
    val successCount: Int? = null,
    val failureReason: String? = null
)
