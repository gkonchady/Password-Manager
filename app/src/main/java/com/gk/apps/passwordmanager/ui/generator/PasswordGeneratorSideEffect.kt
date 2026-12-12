package com.gk.apps.passwordmanager.ui.generator

sealed interface PasswordGeneratorSideEffect {
    data class PasswordSelected(val password: String) : PasswordGeneratorSideEffect
    data class CopyToClipboard(val text: String) : PasswordGeneratorSideEffect
}
